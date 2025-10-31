package ru.open.source.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.open.source.wallet.dto.enums.OperationType;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO для запроса операции с кошельком.
 * <p>
 * Содержит идентификатор кошелька, тип операции (DEPOSIT/WITHDRAW) и сумму транзакции.
 * </p>
 *
 *  * @author agent
 *  * @since 30.10.2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Запрос на операцию с кошельком")
public class WalletRequest {

    @Schema(description = "UUID кошелька, с которым производится операция", example = "11111111-1111-1111-1111-111111111111", required = true)
    private UUID walletId;

    @Schema(description = "Тип операции: пополнение или снятие", required = true)
    private OperationType operationType;

    @Schema(description = "Сумма операции", example = "100.50", required = true)
    private BigDecimal amount;
}