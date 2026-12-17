package com.nexabank.customer.presentation.exception;

import com.nexabank.customer.application.exception.ConcurrentCustomerModificationException;
import com.nexabank.customer.application.exception.CustomerNotFoundException;
import com.nexabank.customer.application.exception.CustomerNumberConflictException;
import com.nexabank.customer.application.exception.CustomerNumberExhaustedException;
import com.nexabank.customer.domain.exception.CustomerStateException;
import com.nexabank.customer.domain.exception.CustomerValidationException;
import com.nexabank.customer.presentation.response.ApiResponse;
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

    @ExceptionHandler(CustomerValidationException.class)
    ResponseEntity<ApiResponse<Void>> domainValidation(CustomerValidationException ex) {
        return respond(HttpStatus.UNPROCESSABLE_ENTITY, "DOMAIN_VALIDATION_ERROR", ex.getMessage(), null);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> notFound(CustomerNotFoundException ex) {
        return respond(HttpStatus.NOT_FOUND, "CUSTOMER_NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler(CustomerStateException.class)
    ResponseEntity<ApiResponse<Void>> stateConflict(CustomerStateException ex) {
        return respond(HttpStatus.CONFLICT, "CUSTOMER_STATE_CONFLICT", ex.getMessage(), null);
    }

    @ExceptionHandler(CustomerNumberConflictException.class)
    ResponseEntity<ApiResponse<Void>> numberConflict(CustomerNumberConflictException ex) {
        return respond(HttpStatus.CONFLICT, "CUSTOMER_NUMBER_CONFLICT", ex.getMessage(), null);
    }

    @ExceptionHandler(CustomerNumberExhaustedException.class)
    ResponseEntity<ApiResponse<Void>> numberExhausted(CustomerNumberExhaustedException ex) {
        log.error("Customer number sequence exhausted");
        return respond(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", ex.getMessage(), null);
    }

    @ExceptionHandler({ConcurrentCustomerModificationException.class, OptimisticLockingFailureException.class})
    ResponseEntity<ApiResponse<Void>> concurrentModification(Exception ex) {
        return respond(HttpStatus.CONFLICT, "CONCURRENT_MODIFICATION", "Customer was modified by another request", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> integrity(DataIntegrityViolationException ex) {
        log.error("Unexpected database constraint failure: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Internal server error", null);
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ResponseEntity<ApiResponse<Void>> unavailable(Exception ex) {
        log.error("Database unavailable: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "Service temporarily unavailable", null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
        log.error("Unexpected customer API failure: type={}", ex.getClass().getSimpleName());
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "Internal server error", null);
    }

    private <T> ResponseEntity<ApiResponse<T>> respond(@NonNull HttpStatus status, String code, String message, T data) {
        return ResponseEntity.status(status).body(ApiResponse.error(code, message, data, clock));
    }
}
