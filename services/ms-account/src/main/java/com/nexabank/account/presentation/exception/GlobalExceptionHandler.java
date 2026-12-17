package com.nexabank.account.presentation.exception;

import com.nexabank.account.application.exception.AccountNotFoundException;
import com.nexabank.account.application.exception.AccountNumberConflictException;
import com.nexabank.account.application.exception.AccountNumberExhaustedException;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.exception.CustomerNotFoundException;
import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
import com.nexabank.account.domain.exception.AccountStateException;
import com.nexabank.account.domain.exception.AccountValidationException;
import com.nexabank.account.presentation.response.ApiResponse;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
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
            MissingRequestHeaderException.class, IllegalArgumentException.class})
    ResponseEntity<ApiResponse<Void>> badRequest(Exception ex) {
        return respond(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Invalid request parameters", null);
    }

    @ExceptionHandler(AccountValidationException.class)
    ResponseEntity<ApiResponse<Void>> domainValidation(AccountValidationException ex) {
        return respond(HttpStatus.UNPROCESSABLE_ENTITY, "DOMAIN_VALIDATION_ERROR", ex.getMessage(), null);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> accountNotFound(AccountNotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> customerNotFound(CustomerNotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler(AccountStateException.class)
    ResponseEntity<ApiResponse<Void>> stateConflict(AccountStateException ex) {
        return respond(HttpStatus.CONFLICT, "ACCOUNT_STATE_CONFLICT", ex.getMessage(), null);
    }

    @ExceptionHandler(AccountNumberConflictException.class)
    ResponseEntity<ApiResponse<Void>> numberConflict(AccountNumberConflictException ex) {
        return respond(HttpStatus.CONFLICT, "ACCOUNT_NUMBER_CONFLICT", ex.getMessage(), null);
    }

    @ExceptionHandler({ConcurrentAccountModificationException.class, OptimisticLockingFailureException.class})
    ResponseEntity<ApiResponse<Void>> concurrentModification(Exception ex) {
        return respond(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION", "Account was modified by another request", null);
    }

    @ExceptionHandler({CustomerServiceUnavailableException.class, AccountNumberExhaustedException.class,
            DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ResponseEntity<ApiResponse<Void>> unavailable(Exception ex) {
        log.error("Account dependency unavailable: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "Service temporarily unavailable", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> integrity(DataIntegrityViolationException ex) {
        log.error("Unexpected database constraint failure: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Internal server error", null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
        log.error("Unexpected account API failure: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Internal server error", null);
    }

    private <T> ResponseEntity<ApiResponse<T>> respond(@NonNull HttpStatus status, String code, String message, T data) {
        return ResponseEntity.status(status).body(ApiResponse.error(code, message, data, clock));
    }
}
