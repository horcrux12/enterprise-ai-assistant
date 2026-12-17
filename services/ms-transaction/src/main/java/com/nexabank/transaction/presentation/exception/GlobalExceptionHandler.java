package com.nexabank.transaction.presentation.exception;

import com.nexabank.transaction.application.exception.AccountNotFoundException;
import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.nexabank.transaction.application.exception.DuplicateExternalRefConflictException;
import com.nexabank.transaction.application.exception.TransactionAccessDeniedException;
import com.nexabank.transaction.application.exception.TransactionNotFoundException;
import com.nexabank.transaction.domain.exception.TransactionValidationException;
import com.nexabank.transaction.presentation.response.ApiResponse;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private final Clock clock;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Map<String, String>>> validation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return respond(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", fields);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, IllegalArgumentException.class})
    ResponseEntity<ApiResponse<Void>> badRequest(Exception ex) {
        return respond(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Invalid request parameters", null);
    }

    @ExceptionHandler(DuplicateExternalRefConflictException.class)
    ResponseEntity<ApiResponse<Void>> duplicateExternalRef(DuplicateExternalRefConflictException ex) {
        return respond(HttpStatus.CONFLICT, "DUPLICATE_EXTERNAL_REF", ex.getMessage(), null);
    }

    @ExceptionHandler(TransactionValidationException.class)
    ResponseEntity<ApiResponse<Void>> domainValidation(TransactionValidationException ex) {
        return respond(HttpStatus.UNPROCESSABLE_ENTITY, "DOMAIN_VALIDATION_ERROR", ex.getMessage(), null);
    }

    @ExceptionHandler(TransactionAccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> forbidden(TransactionAccessDeniedException ex) {
        return respond(HttpStatus.FORBIDDEN, "ACCESS_DENIED", ex.getMessage(), null);
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> transactionNotFound(TransactionNotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> accountNotFound(AccountNotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler({AccountServiceUnavailableException.class,
            DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ResponseEntity<ApiResponse<Void>> unavailable(Exception ex) {
        log.error("Transaction dependency unavailable: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "Service temporarily unavailable", null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiResponse<Void>> methodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return respond(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Method not allowed", null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
        log.error("Unexpected transaction API failure: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Internal server error", null);
    }

    private <T> ResponseEntity<ApiResponse<T>> respond(@NonNull HttpStatus status, String code, String message, T data) {
        return ResponseEntity.status(status).body(ApiResponse.error(code, message, data, clock));
    }
}
