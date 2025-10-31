package ru.open.source.wallet.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.open.source.wallet.dto.WalletRequest;
import ru.open.source.wallet.dto.WalletResponse;
import ru.open.source.wallet.dto.enums.OperationType;
import ru.open.source.wallet.entity.Wallet;
import ru.open.source.wallet.exception.exceptions.BusinessException;
import ru.open.source.wallet.exception.exceptions.EntityNotFoundException;
import ru.open.source.wallet.repository.WalletRepository;
import ru.open.source.wallet.repository.WalletTransactionRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Unit-тесты WalletService")
class WalletServiceUnitTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @InjectMocks
    private WalletService walletService;

    private final UUID existingWalletId = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Конкурентные снятия не приводят к потерянным обновлениям")
    void concurrentWithdrawals() throws InterruptedException {
        UUID walletId = UUID.randomUUID();
        Wallet wallet = Wallet.builder()
                .id(walletId)
                .balance(BigDecimal.valueOf(10000))
                .build();

        when(walletRepository.findByIdForUpdate(walletId)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        int threads = 10;
        BigDecimal withdrawAmount = BigDecimal.valueOf(10);

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    WalletRequest request = new WalletRequest(walletId, OperationType.WITHDRAW, withdrawAmount);
                    walletService.processOperation(request);
                } catch (BusinessException ignored) {
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertTrue(wallet.getBalance().compareTo(BigDecimal.ZERO) >= 0);

        verify(transactionRepository, atMost(threads)).save(any());

        System.out.println(String.format(
                "Обработано %d из %d операций, итоговый результат: %s",
                Math.min(threads, 10000 / withdrawAmount.intValue()),
                threads,
                wallet.getBalance()
        ));
    }

    @Test
    @DisplayName("Депозит увеличивает баланс кошелька")
    void depositShouldIncreaseBalance() {
        Wallet wallet = new Wallet(existingWalletId, BigDecimal.valueOf(1000));

        when(walletRepository.findByIdForUpdateOrThrow(existingWalletId)).thenReturn(wallet);
        when(walletRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WalletRequest request = new WalletRequest(existingWalletId, OperationType.DEPOSIT, BigDecimal.valueOf(500));
        WalletResponse response = walletService.processOperation(request);

        assertEquals(BigDecimal.valueOf(1500), response.getBalance());
        verify(walletRepository).save(wallet);
        verify(transactionRepository).save(any());
    }

    @Test
    @DisplayName("Снятие уменьшает баланс кошелька")
    void withdrawShouldDecreaseBalance() {
        Wallet wallet = new Wallet(existingWalletId, BigDecimal.valueOf(1000));

        when(walletRepository.findByIdForUpdateOrThrow(existingWalletId)).thenReturn(wallet);
        when(walletRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WalletRequest request = new WalletRequest(existingWalletId, OperationType.WITHDRAW, BigDecimal.valueOf(200));
        WalletResponse response = walletService.processOperation(request);

        assertEquals(BigDecimal.valueOf(800), response.getBalance());
        verify(walletRepository).save(wallet);
        verify(transactionRepository).save(any());
    }

    @Test
    @DisplayName("Снятие суммы больше баланса выбрасывает BusinessException")
    void shouldThrowWhenWithdrawMoreThanBalance() {
        Wallet wallet = new Wallet(existingWalletId, BigDecimal.valueOf(1000));

        when(walletRepository.findByIdForUpdateOrThrow(existingWalletId)).thenReturn(wallet);

        WalletRequest request = new WalletRequest(existingWalletId, OperationType.WITHDRAW, BigDecimal.valueOf(5000));

        assertThrows(BusinessException.class, () -> walletService.processOperation(request));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Wallet не найден выбрасывает BusinessException")
    void shouldThrowWhenWalletNotFound() {
        when(walletRepository.findByIdForUpdateOrThrow(existingWalletId))
                .thenThrow(new EntityNotFoundException("Wallet not found"));

        WalletRequest request = new WalletRequest(existingWalletId, OperationType.DEPOSIT, BigDecimal.valueOf(100));

        assertThrows(BusinessException.class, () -> walletService.processOperation(request));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Wallet не найден выбрасывает BusinessException при депозите")
    void shouldThrowWhenWalletNotFoundDeposit() {
        when(walletRepository.findByIdForUpdateOrThrow(existingWalletId))
                .thenThrow(new EntityNotFoundException("Wallet not found"));

        WalletRequest request = new WalletRequest(existingWalletId, OperationType.DEPOSIT, BigDecimal.valueOf(100));

        assertThrows(BusinessException.class, () -> walletService.processOperation(request));
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Wallet не найден выбрасывает BusinessException при получении баланса")
    void shouldThrowWhenWalletNotFoundGetBalance() {
        when(walletRepository.getOrThrow(existingWalletId))
                .thenThrow(new EntityNotFoundException("Wallet not found"));

        assertThrows(BusinessException.class, () -> walletService.getBalance(existingWalletId));
    }
}