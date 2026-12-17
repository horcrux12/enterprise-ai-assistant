package com.nexabank.transaction;

import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSort;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.nexabank.transaction.application.exception.DuplicateExternalRefConflictException;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import com.nexabank.transaction.domain.model.TransactionDirection;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = TransactionApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = "TRANSACTION_DB_PASSWORD=isolated-test-only")
class TransactionIntegrationIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @Autowired TransactionUseCases useCases;
    @MockitoBean AccountLookupPort accountLookup;

    @Test
    void idempotentInsertHalfOpenRangeDeterministicPaginationAndExactAggregation() {
        UUID accountId = UUID.randomUUID();
        UUID emptyAccountId = UUID.randomUUID();
        when(accountLookup.findById(accountId))
                .thenReturn(Optional.of(new AccountSnapshot(accountId, UUID.randomUUID(), "USD", "OPEN")));
        when(accountLookup.findById(emptyAccountId))
                .thenReturn(Optional.of(new AccountSnapshot(emptyAccountId, UUID.randomUUID(), "USD", "OPEN")));

        Instant tFrom = Instant.parse("2026-03-01T00:00:00Z");
        Instant tMid = Instant.parse("2026-03-01T12:00:00Z");
        Instant tTo = Instant.parse("2026-03-02T00:00:00Z");

        var first = useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-001", TransactionDirection.CREDIT, new BigDecimal("100.10"), "USD", tFrom, "SALARY"));
        var replay = useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-001", TransactionDirection.CREDIT, new BigDecimal("100.10"), "USD", tFrom, "SALARY"));
        assertEquals(first.id(), replay.id());

        assertThrows(DuplicateExternalRefConflictException.class, () -> useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-001", TransactionDirection.CREDIT, new BigDecimal("999.99"), "USD", tFrom, "SALARY")));

        var tie1 = useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-002", TransactionDirection.CREDIT, new BigDecimal("25.25"), "USD", tMid, "REFUND"));
        var tie2 = useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-003", TransactionDirection.DEBIT, new BigDecimal("40.05"), "USD", tMid, "GROCERIES"));
        useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-SYNTH-004", TransactionDirection.DEBIT, new BigDecimal("10.00"), "USD", tTo, "UTILITIES"));

        var page0 = useCases.list(new ListTransactionsQuery(0, 2, TransactionSort.OCCURRED_AT, true, accountId, tFrom, tTo));
        var page1 = useCases.list(new ListTransactionsQuery(1, 2, TransactionSort.OCCURRED_AT, true, accountId, tFrom, tTo));
        assertEquals(3, page0.pagination().totalElements());
        assertEquals(2, page0.transactions().size());
        assertEquals(1, page1.transactions().size());
        var expectedFirstTieId = tie1.id().toString().compareTo(tie2.id().toString()) <= 0 ? tie1.id() : tie2.id();
        var expectedSecondTieId = tie1.id().toString().compareTo(tie2.id().toString()) <= 0 ? tie2.id() : tie1.id();
        assertEquals(expectedFirstTieId, page0.transactions().get(0).id());
        assertEquals(expectedSecondTieId, page0.transactions().get(1).id());
        assertEquals(first.id(), page1.transactions().get(0).id());

        var summary = useCases.summarize(new TransactionSummaryQuery(accountId, tFrom, tTo));
        assertEquals(1, summary.currencies().size());
        var usd = summary.currencies().getFirst();
        assertEquals("USD", usd.currency());
        assertEquals(3, usd.count());
        assertEquals(new BigDecimal("125.35"), usd.totalCredit());
        assertEquals(new BigDecimal("40.05"), usd.totalDebit());
        assertEquals(new BigDecimal("85.30"), usd.netAmount());

        var emptySummary = useCases.summarize(new TransactionSummaryQuery(emptyAccountId, tFrom, tTo));
        assertTrue(emptySummary.currencies().isEmpty());
    }

    @Test
    void httpReadListSummaryAndUpstreamFailureMappingWithoutPublicWrites() throws Exception {
        UUID accountId = UUID.randomUUID();
        UUID missingAccountId = UUID.randomUUID();
        UUID unavailableAccountId = UUID.randomUUID();
        when(accountLookup.findById(accountId))
                .thenReturn(Optional.of(new AccountSnapshot(accountId, UUID.randomUUID(), "IDR", "OPEN")));
        when(accountLookup.findById(missingAccountId)).thenReturn(Optional.empty());
        when(accountLookup.findById(unavailableAccountId)).thenThrow(new AccountServiceUnavailableException());

        Instant t0 = Instant.parse("2026-04-01T00:00:00Z");
        Instant t1 = Instant.parse("2026-04-01T06:00:00Z");
        Instant t2 = Instant.parse("2026-04-02T00:00:00Z");

        var tx1 = useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-HTTP-1", TransactionDirection.CREDIT, new BigDecimal("500.00"), "IDR", t0, "DEPOSIT"));
        useCases.importFixture(new ImportTransactionCommand(
                accountId, "EXT-HTTP-2", TransactionDirection.DEBIT, new BigDecimal("125.50"), "IDR", t1, "TRANSFER"));

        mvc.perform(get("/api/v1/transactions/{id}", tx1.id()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.externalRef").value("EXT-HTTP-1"));
        mvc.perform(get("/api/v1/transactions/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("TRANSACTION_NOT_FOUND"));

        mvc.perform(get("/api/v1/transactions")
                        .param("accountId", accountId.toString())
                        .param("from", t0.toString())
                        .param("to", t2.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.transactions.length()").value(2))
                .andExpect(jsonPath("$.data.pagination.totalElements").value(2));

        mvc.perform(get("/api/v1/transactions/summary")
                        .param("accountId", accountId.toString())
                        .param("from", t0.toString())
                        .param("to", t2.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currencies[0].currency").value("IDR"))
                .andExpect(jsonPath("$.data.currencies[0].count").value(2))
                .andExpect(jsonPath("$.data.currencies[0].netAmount").value(374.5));

        mvc.perform(get("/api/v1/transactions").param("accountId", missingAccountId.toString()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
        mvc.perform(get("/api/v1/transactions/summary").param("accountId", unavailableAccountId.toString()))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.code").value("SERVICE_UNAVAILABLE"));

        mvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/transactions")
                        .param("accountId", accountId.toString())
                        .param("from", t2.toString())
                        .param("to", t0.toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/transactions").param("accountId", accountId.toString()).param("size", "101"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(post("/api/v1/transactions").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed()).andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void healthAndOpenApiAreAvailableLocally() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/transactions'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transactions'].post").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/v1/transactions/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/transactions/summary'].get").exists())
                .andExpect(jsonPath("$.components.schemas.TransactionResponse.properties.id.format").value("uuid"))
                .andExpect(jsonPath("$.components.schemas.TransactionListResponse.properties.transactions.type").value("array"))
                .andExpect(jsonPath("$.components.schemas.TransactionSummaryResponse.properties.currencies.type").value("array"));
    }
}
