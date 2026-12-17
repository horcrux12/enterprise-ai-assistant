package com.nexabank.transaction.presentation;

import com.nexabank.transaction.application.exception.AccountNotFoundException;
import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.nexabank.transaction.application.exception.TransactionAccessDeniedException;
import com.nexabank.transaction.application.exception.TransactionNotFoundException;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.domain.exception.TransactionValidationException;
import com.nexabank.transaction.presentation.exception.GlobalExceptionHandler;
import com.nexabank.transaction.presentation.rest.TransactionController;
import java.time.Clock;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionErrorResponseTest {
    static Stream<Arguments> listFailures() {
        return Stream.of(
                Arguments.of(new TransactionAccessDeniedException(), 403, "ACCESS_DENIED"),
                Arguments.of(new AccountNotFoundException(), 404, "ACCOUNT_NOT_FOUND"),
                Arguments.of(new TransactionValidationException("Invalid currency"), 422, "DOMAIN_VALIDATION_ERROR"),
                Arguments.of(new AccountServiceUnavailableException(), 503, "SERVICE_UNAVAILABLE"),
                Arguments.of(new DataAccessResourceFailureException("internal detail"), 503, "SERVICE_UNAVAILABLE"),
                Arguments.of(new IllegalStateException("internal detail"), 500, "INTERNAL_SERVER_ERROR"));
    }

    static Stream<Arguments> byIdFailures() {
        return Stream.of(
                Arguments.of(new TransactionNotFoundException(), 404, "TRANSACTION_NOT_FOUND"),
                Arguments.of(new TransactionAccessDeniedException(), 403, "ACCESS_DENIED"));
    }

    @ParameterizedTest
    @MethodSource("listFailures")
    void listMapsFailuresToPublicErrors(RuntimeException failure, int statusCode, String code) throws Exception {
        var useCases = mock(TransactionUseCases.class);
        when(useCases.list(any())).thenThrow(failure);
        var clock = Clock.systemUTC();
        var mvc = MockMvcBuilders.standaloneSetup(new TransactionController(useCases, clock))
                .setControllerAdvice(new GlobalExceptionHandler(clock)).build();
        mvc.perform(get("/api/v1/transactions").param("accountId", UUID.randomUUID().toString()))
                .andExpect(status().is(statusCode)).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(content().string(not(containsString("internal detail"))));
    }

    @ParameterizedTest
    @MethodSource("byIdFailures")
    void getByIdMapsFailuresToPublicErrors(RuntimeException failure, int statusCode, String code) throws Exception {
        var useCases = mock(TransactionUseCases.class);
        when(useCases.getById(any())).thenThrow(failure);
        var clock = Clock.systemUTC();
        var mvc = MockMvcBuilders.standaloneSetup(new TransactionController(useCases, clock))
                .setControllerAdvice(new GlobalExceptionHandler(clock)).build();
        mvc.perform(get("/api/v1/transactions/{id}", UUID.randomUUID()))
                .andExpect(status().is(statusCode)).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(code));
    }
}
