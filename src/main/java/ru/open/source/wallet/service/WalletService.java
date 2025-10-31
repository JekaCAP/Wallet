package ru.open.source.wallet.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.open.source.wallet.dto.WalletRequest;
import ru.open.source.wallet.dto.WalletResponse;
import ru.open.source.wallet.entity.Wallet;
import ru.open.source.wallet.entity.WalletTransaction;
import ru.open.source.wallet.exception.exceptions.BusinessException;
import ru.open.source.wallet.exception.exceptions.EntityNotFoundException;
import ru.open.source.wallet.repository.WalletRepository;
import ru.open.source.wallet.repository.WalletTransactionRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * WalletService — сервис для управления кошельками.
 * <p>
 * Предоставляет методы для проведения операций с кошельком (депозит, вывод средств)
 * и получения текущего баланса. Обрабатывает бизнес-логику, проверяет достаточность
 * средств при выводе и сохраняет транзакции.
 * </p>
 * <p>
 * Использует пессимистичную блокировку для предотвращения
 * гонок при одновременных операциях.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    @Transactional
    public WalletResponse processOperation(WalletRequest request) {
        Wallet wallet;
        try {
            wallet = walletRepository.findByIdForUpdateOrThrow(request.getWalletId());
        } catch (EntityNotFoundException e) {
            throw new BusinessException("Wallet not found");
        }

        BigDecimal newBalance;
        switch (request.getOperationType()) {
            case DEPOSIT -> newBalance = wallet.getBalance().add(request.getAmount());
            case WITHDRAW -> {
                if (wallet.getBalance().compareTo(request.getAmount()) < 0) {
                    throw new BusinessException("Insufficient funds");
                }
                newBalance = wallet.getBalance().subtract(request.getAmount());
            }
            default -> throw new BusinessException("Invalid operation type");
        }

        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        WalletTransaction transaction = WalletTransaction.builder()
                .wallet(wallet)
                .amount(request.getAmount())
                .operationType(request.getOperationType())
                .createdAt(Instant.now())
                .build();
        transactionRepository.save(transaction);

        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }

    @Transactional(readOnly = true)
    public WalletResponse getBalance(UUID walletId) {
        Wallet wallet;
        try {
            wallet = walletRepository.getOrThrow(walletId);
        } catch (EntityNotFoundException e) {
            throw new BusinessException("Wallet not found");
        }
        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }
}