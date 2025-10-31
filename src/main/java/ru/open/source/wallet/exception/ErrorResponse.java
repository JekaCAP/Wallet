package ru.open.source.wallet.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ErrorResponse — структура ответа при ошибках API.
 * <p>
 * Используется глобальным обработчиком исключений для возврата кода ошибки,
 * сообщения и временной метки.
 * </p>
 *
 * @author agent
 * @since 30.10.2025
 */
@Getter
@Builder
@AllArgsConstructor
@Schema(description = "Структура ответа при ошибках API")
public class ErrorResponse {

    @Schema(description = "HTTP статус ошибки", example = "400")
    private final int status;

    @Schema(description = "Сообщение об ошибке", example = "Wallet not found")
    private final String message;

    @Schema(description = "Временная метка ошибки в формате ISO-8601", example = "2025-10-31T15:04:13.325Z")
    private final String timestamp;
}