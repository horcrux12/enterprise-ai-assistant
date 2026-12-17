package com.nexabank.customer.presentation;

import com.nexabank.customer.application.exception.CustomerNumberConflictException;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import com.nexabank.customer.presentation.exception.GlobalExceptionHandler;
import com.nexabank.customer.presentation.rest.CustomerController;
import java.time.Clock;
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

class CustomerErrorResponseTest {
    static Stream<Arguments> registrationFailures() {
        return Stream.of(
                Arguments.of(new CustomerNumberConflictException(), 409, "CUSTOMER_NUMBER_CONFLICT"),
                Arguments.of(new DataAccessResourceFailureException("internal detail"), 503, "SERVICE_UNAVAILABLE"),
                Arguments.of(new DataIntegrityViolationException("internal detail"), 500, "INTERNAL_SERVER_ERROR"),
                Arguments.of(new IllegalStateException("internal detail"), 500, "INTERNAL_SERVER_ERROR"));
    }

    @ParameterizedTest
    @MethodSource("registrationFailures")
    void registrationMapsFailuresToPublicErrors(RuntimeException failure, int statusCode, String code) throws Exception {
        var useCases = mock(CustomerUseCases.class);
        when(useCases.register(any())).thenThrow(failure);
        var clock = Clock.systemUTC();
        var mvc = MockMvcBuilders.standaloneSetup(new CustomerController(useCases, clock))
                .setControllerAdvice(new GlobalExceptionHandler(clock)).build();
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Synthetic Customer\"}"))
                .andExpect(status().is(statusCode)).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(content().string(not(containsString("internal detail"))));
    }
}
