package com.nexabank.account;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.exception.CustomerServiceUnavailableException;
import com.nexabank.account.application.port.in.AccountUseCases;
import com.nexabank.account.application.port.out.CustomerLookupPort;
import com.nexabank.account.domain.model.AccountStatus;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = AccountApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = "ACCOUNT_DB_PASSWORD=isolated-test-only")
class AccountIntegrationIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired AccountUseCases useCases;
    @Autowired PlatformTransactionManager transactionManager;
    @MockitoBean CustomerLookupPort customerLookup;

    @Test
    void apiOpenReadListCloseAndErrorMappingWorkEndToEnd() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID missingCustomerId = UUID.randomUUID();
        UUID unavailableCustomerId = UUID.randomUUID();
        when(customerLookup.exists(customerId)).thenReturn(true);
        when(customerLookup.exists(missingCustomerId)).thenReturn(false);
        when(customerLookup.exists(unavailableCustomerId)).thenThrow(new CustomerServiceUnavailableException());

        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"" + missingCustomerId + "\",\"currency\":\"USD\"}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));

        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"" + unavailableCustomerId + "\",\"currency\":\"USD\"}"))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("SERVICE_UNAVAILABLE"));

        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"" + customerId + "\",\"currency\":\"12A\"}"))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("DOMAIN_VALIDATION_ERROR"));

        mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("{\"currency\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        var opened = mvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"" + customerId + "\",\"currency\":\"usd\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.currency").value("USD"))
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andReturn();
        JsonNode data = mapper.readTree(opened.getResponse().getContentAsString()).get("data");
        String accountId = data.get("id").asText();
        String accountNumber = data.get("accountNumber").asText();
        String etag = opened.getResponse().getHeader("ETag");
        assertTrue(accountNumber.matches("ACCT-[0-9]{10}"));
        assertTrue(opened.getResponse().getHeader("Location").endsWith("/api/v1/accounts/" + accountId));
        assertNotNull(etag);

        mvc.perform(get("/api/v1/accounts/{id}", accountId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.accountNumber").value(accountNumber));

        mvc.perform(get("/api/v1/accounts").param("customerId", customerId.toString()).param("status", "OPEN"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.accounts.length()").value(1))
                .andExpect(jsonPath("$.data.pagination.totalElements").value(1));

        mvc.perform(get("/api/v1/accounts").param("size", "101"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/accounts").param("sort", "id;drop,desc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/accounts/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));

        mvc.perform(post("/api/v1/accounts/{id}/close", accountId))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(post("/api/v1/accounts/{id}/close", accountId).header("If-Match", "\"99\""))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONCURRENT_MODIFICATION"));

        var closed = mvc.perform(post("/api/v1/accounts/{id}/close", accountId).header("If-Match", etag))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("CLOSED"))
                .andReturn();
        String closedEtag = closed.getResponse().getHeader("ETag");
        mvc.perform(post("/api/v1/accounts/{id}/close", accountId).header("If-Match", closedEtag))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("ACCOUNT_STATE_CONFLICT"));
    }

    @Test
    void healthAndOpenApiAreAvailableLocally() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/accounts'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/accounts/{id}/close'].post").exists())
                .andExpect(jsonPath("$.components.schemas.AccountResponse.properties.id.format").value("uuid"))
                .andExpect(jsonPath("$.components.schemas.AccountListResponse.properties.accounts.type").value("array"))
                .andExpect(jsonPath("$.components.schemas.PaginationResponse.properties.totalElements.type").value("integer"));
    }

    @Test
    void concurrentOpensGenerateUniqueNumbersAndConcurrentClosesAvoidLostUpdates() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(customerLookup.exists(customerId)).thenReturn(true);

        int count = 6;
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(count);
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                futures.add(executor.submit(() -> {
                    assertTrue(start.await(10, TimeUnit.SECONDS));
                    return useCases.open(new OpenAccountCommand(customerId, "IDR")).accountNumber();
                }));
            }
            start.countDown();
            var numbers = new HashSet<String>();
            for (var future : futures) numbers.add(future.get(60, TimeUnit.SECONDS));
            assertEquals(count, numbers.size());
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }

        var target = useCases.open(new OpenAccountCommand(customerId, "USD"));
        var bothRead = new CountDownLatch(2);
        var template = new TransactionTemplate(transactionManager);
        var closeExecutor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> closeFutures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                closeFutures.add(closeExecutor.submit(() -> {
                    try {
                        template.executeWithoutResult(status -> {
                            var snapshot = useCases.getById(target.id());
                            bothRead.countDown();
                            try {
                                assertTrue(bothRead.await(10, TimeUnit.SECONDS));
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException(ex);
                            }
                            useCases.close(new CloseAccountCommand(target.id(), snapshot.version()));
                        });
                        return true;
                    } catch (ConcurrentAccountModificationException | OptimisticLockingFailureException ex) {
                        return false;
                    }
                }));
            }
            int successes = 0;
            for (var future : closeFutures) if (future.get(60, TimeUnit.SECONDS)) successes++;
            assertEquals(1, successes);
            var persisted = useCases.getById(target.id());
            assertEquals(AccountStatus.CLOSED, persisted.status());
            assertEquals(1L, persisted.version());
        } finally {
            closeExecutor.shutdownNow();
            assertTrue(closeExecutor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }
}
