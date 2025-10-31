package ru.open.source.wallet.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.open.source.wallet.dto.WalletRequest;
import ru.open.source.wallet.dto.WalletResponse;
import ru.open.source.wallet.service.WalletService;

import java.util.UUID;

/**
 * Контроллер для управления кошельками и транзакциями.
 * <p>
 * Поддерживает операции пополнения, снятия и получение баланса.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Wallet API", description = "API для работы с кошельками и транзакциями")
public class WalletController {

    private final WalletService walletService;

    /**
     * Обрабатывает операцию с кошельком.
     * <p>
     * Тип операции определяется в поле {@link WalletRequest#operationType} (DEPOSIT/WITHDRAW).
     * </p>
     *
     * @param request DTO с данными операции
     * @return баланс кошелька после операции
     */
    @PostMapping("/wallet")
    @Operation(summary = "Обработать операцию с кошельком", description = "Пополнение или снятие средств")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Операция успешно выполнена"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации или бизнес-логики"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ResponseEntity<WalletResponse> processOperation(@RequestBody WalletRequest request) {
        return ResponseEntity.ok(walletService.processOperation(request));
    }

    /**
     * Возвращает текущий баланс кошелька.
     *
     * @param walletId UUID кошелька
     * @return баланс кошелька
     */
    @GetMapping("/wallets/{walletId}")
    @Operation(summary = "Получить баланс кошелька")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Баланс успешно возвращен"),
            @ApiResponse(responseCode = "400", description = "Кошелек не найден или некорректный UUID"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ResponseEntity<WalletResponse> getBalance(@PathVariable("walletId") UUID walletId) {
        return ResponseEntity.ok(walletService.getBalance(walletId));
    }
}