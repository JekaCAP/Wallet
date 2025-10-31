package ru.open.source.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO для ответа с балансом кошелька.
 * <p>
 * Содержит идентификатор кошелька и текущий баланс.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Ответ с балансом кошелька")
public class WalletResponse {

    @Schema(description = "UUID кошелька", example = "11111111-1111-1111-1111-111111111111")
    private UUID walletId;

    @Schema(description = "Текущий баланс кошелька", example = "1500.00")
    private BigDecimal balance;
}