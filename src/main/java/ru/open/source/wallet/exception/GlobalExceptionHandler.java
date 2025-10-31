package ru.open.source.wallet.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.open.source.wallet.exception.exceptions.BusinessException;
import ru.open.source.wallet.exception.exceptions.EntityNotFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * GlobalExceptionHandler — глобальный обработчик исключений Spring Boot.
 * <p>
 * Обрабатывает различные виды ошибок приложения и формирует
 * стандартизированный ответ с HTTP-статусом, сообщением и временной меткой.
 * </p>
 * <ul>
 *     <li>BusinessException → 400 Bad Request</li>
 *     <li>EntityNotFoundException → 400 Bad Request</li>
 *     <li>IllegalArgumentException → 400 Bad Request</li>
 *     <li>InvalidFormatException / HttpMessageNotReadableException → 400 Bad Request</li>
 *     <li>MethodArgumentNotValidException → 400 Bad Request (валидация DTO)</li>
 *     <li>Все остальные исключения → 500 Internal Server Error</li>
 * </ul>
 * <p>
 * Используется совместно с {@link ErrorResponse} для формирования JSON-ответа.
 * </p>
 *
 * @author agent
 * @since 31.10.2025
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(EntityNotFoundException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArg(IllegalArgumentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, InvalidFormatException.class})
    public ResponseEntity<ErrorResponse> handleInvalidJson(Exception ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request body");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        ex.printStackTrace();
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.builder()
                        .status(status.value())
                        .message(message)
                        .timestamp(Instant.now().toString())
                        .build());
    }
}