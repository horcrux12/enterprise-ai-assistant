package com.nexabank.transaction;

import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = TransactionApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("local-fixture")
@Testcontainers
@TestPropertySource(properties = "TRANSACTION_DB_PASSWORD=isolated-test-only")
class TransactionFixtureBatchIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @MockitoBean AccountLookupPort accountLookup;

    @Test
    void localFixtureBatchEndpointImportsAndDeduplicatesIdempotently() throws Exception {
        UUID accountId = UUID.randomUUID();
        when(accountLookup.findById(accountId))
                .thenReturn(Optional.of(new AccountSnapshot(accountId, UUID.randomUUID(), "USD", "OPEN")));

        String payload = """
                {
                  "items": [
                    {
                      "accountId": "%s",
                      "externalRef": "SYNTH-BATCH-0001",
                      "direction": "CREDIT",
                      "amount": 50.25,
                      "currency": "USD",
                      "occurredAt": "2026-02-01T00:00:00Z",
                      "category": "SALARY"
                    },
                    {
                      "accountId": "%s",
                      "externalRef": "SYNTH-BATCH-0002",
                      "direction": "DEBIT",
                      "amount": 10.25,
                      "currency": "USD",
                      "occurredAt": "2026-02-01T01:00:00Z",
                      "category": "GROCERIES"
                    }
                  ]
                }
                """.formatted(accountId, accountId);

        mvc.perform(post("/internal/fixtures/transactions/batch")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requested").value(2))
                .andExpect(jsonPath("$.data.inserted").value(2))
                .andExpect(jsonPath("$.data.skippedIdempotent").value(0));

        mvc.perform(post("/internal/fixtures/transactions/batch")
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requested").value(2))
                .andExpect(jsonPath("$.data.inserted").value(0))
                .andExpect(jsonPath("$.data.skippedIdempotent").value(2));
    }
}
