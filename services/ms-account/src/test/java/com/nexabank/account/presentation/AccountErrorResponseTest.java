package com.nexabank.account.presentation;

import com.nexabank.account.application.exception.AccountNotFoundException;
import com.nexabank.account.application.exception.AccountNumberConflictException;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.exception.CustomerNotFoundException;
import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
import com.nexabank.account.application.port.in.AccountUseCases;
import com.nexabank.account.domain.exception.AccountStateException;
import com.nexabank.account.domain.exception.AccountValidationException;
import com.nexabank.account.presentation.exception.GlobalExceptionHandler;
import com.nexabank.account.presentation.rest.AccountController;
import java.time.Clock;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountErrorResponseTest {
    static Stream<Arguments> openFailures() {
        return Stream.of(
                Arguments.of(new CustomerNotFoundException(), 404, "CUSTOMER_NOT_FOUND"),
                Arguments.of(new AccountNumberConflictException(), 409, "ACCOUNT_NUMBER_CONFLICT"),
                Arguments.of(new AccountValidationException("Invalid currency"), 422, "DOMAIN_VALIDATION_ERROR"),
                Arguments.of(new CustomerServiceUnavailableException(), 503, "SERVICE_UNAVAILABLE"),
                Arguments.of(new DataAccessResourceFailureException("internal detail"), 503, "SERVICE_UNAVAILABLE"),
                Arguments.of(new DataIntegrityViolationException("internal detail"), 500, "INTERNAL_SERVER_ERROR"),
                Arguments.of(new IllegalStateException("internal detail"), 500, "INTERNAL_SERVER_ERROR"));
    }

    static Stream<Arguments> closeFailures() {
        return Stream.of(
                Arguments.of(new AccountNotFoundException(), 404, "ACCOUNT_NOT_FOUND"),
                Arguments.of(new AccountStateException("Account is already closed"), 409, "ACCOUNT_STATE_CONFLICT"),
                Arguments.of(new ConcurrentAccountModificationException(), 409, "CONCURRENT_MODIFICATION"));
    }

    @ParameterizedTest
    @MethodSource("openFailures")
    void openMapsFailuresToPublicErrors(RuntimeException failure, int statusCode, String code) throws Exception {
        var useCases = mock(AccountUseCases.class);
        when(useCases.open(any())).thenThrow(failure);
        var clock = Clock.systemUTC();
        var mvc = MockMvcBuilders.standaloneSetup(new AccountController(useCases, clock))
                .setControllerAdvice(new GlobalExceptionHandler(clock)).build();
        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"" + UUID.randomUUID() + "\",\"currency\":\"USD\"}"))
                .andExpect(status().is(statusCode)).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(content().string(not(containsString("internal detail"))));
    }

    @ParameterizedTest
    @MethodSource("closeFailures")
    void closeMapsFailuresToPublicErrors(RuntimeException failure, int statusCode, String code) throws Exception {
        var useCases = mock(AccountUseCases.class);
        when(useCases.close(any())).thenThrow(failure);
        var clock = Clock.systemUTC();
        var mvc = MockMvcBuilders.standaloneSetup(new AccountController(useCases, clock))
                .setControllerAdvice(new GlobalExceptionHandler(clock)).build();
        mvc.perform(post("/api/v1/accounts/{id}/close", UUID.randomUUID()).header("If-Match", "\"0\""))
                .andExpect(status().is(statusCode)).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(code));
    }
}
