package ru.open.source.wallet.dto.enums;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Тип операции с кошельком.
 * <p>
 * Используется для указания направления транзакции: пополнение или снятие средств.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@Schema(description = "Тип операции с кошельком: DEPOSIT — пополнение, WITHDRAW — снятие")
public enum OperationType {

    @Schema(description = "Пополнение кошелька")
    DEPOSIT,

    @Schema(description = "Снятие средств с кошелька")
    WITHDRAW
}