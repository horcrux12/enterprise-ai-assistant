package com.nexabank.transaction.application;

import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSort;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import com.nexabank.transaction.application.dto.result.PageResult;
import com.nexabank.transaction.application.exception.AccountNotFoundException;
import com.nexabank.transaction.application.exception.AccountServiceUnavailableException;
import com.nexabank.transaction.application.exception.TransactionAccessDeniedException;
import com.nexabank.transaction.application.exception.TransactionNotFoundException;
import com.nexabank.transaction.application.port.out.AccountAccessPolicy;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import com.nexabank.transaction.application.port.out.TransactionRepository;
import com.nexabank.transaction.application.service.TransactionService;
import com.nexabank.transaction.domain.exception.TransactionValidationException;
import com.nexabank.transaction.domain.model.AccountRef;
import com.nexabank.transaction.domain.model.CurrencyAggregate;
import com.nexabank.transaction.domain.model.CurrencyCode;
import com.nexabank.transaction.domain.model.ExternalRef;
import com.nexabank.transaction.domain.model.MoneyAmount;
import com.nexabank.transaction.domain.model.Transaction;
import com.nexabank.transaction.domain.model.TransactionCategory;
import com.nexabank.transaction.domain.model.TransactionDirection;
import com.nexabank.transaction.domain.model.TransactionId;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    private static final Instant T0 = Instant.parse("2026-02-01T00:00:00Z");
    private static final AccountAccessPolicy ALLOW_ALL = account -> {};

    @Mock TransactionRepository repository;
    @Mock AccountLookupPort accountLookup;

    @Test
    void validatesAccountCurrencyAndImportsIdempotently() {
        UUID accountId = UUID.randomUUID();
        var service = new TransactionService(repository, accountLookup, ALLOW_ALL);

        when(accountLookup.findById(accountId))
                .thenReturn(Optional.of(new AccountSnapshot(accountId, UUID.randomUUID(), "USD", "OPEN")));
        when(repository.insertIdempotent(any())).thenAnswer(inv -> inv.getArgument(0));

        var imported = service.importFixture(new ImportTransactionCommand(
                accountId, "EXT-1", TransactionDirection.CREDIT, new BigDecimal("42.50"), "usd", T0, "DEPOSIT"));
        assertEquals("USD", imported.currency());
        assertEquals(new BigDecimal("42.50"), imported.amount());

        assertThrows(TransactionValidationException.class, () -> service.importFixture(new ImportTransactionCommand(
                accountId, "EXT-2", TransactionDirection.CREDIT, new BigDecimal("10.00"), "IDR", T0, "DEPOSIT")));

        UUID missingAccountId = UUID.randomUUID();
        when(accountLookup.findById(missingAccountId)).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> service.importFixture(new ImportTransactionCommand(
                missingAccountId, "EXT-3", TransactionDirection.DEBIT, new BigDecimal("5.00"), "USD", T0, "FEE")));

        UUID outageAccountId = UUID.randomUUID();
        when(accountLookup.findById(outageAccountId)).thenThrow(new AccountServiceUnavailableException());
        assertThrows(AccountServiceUnavailableException.class, () -> service.importFixture(new ImportTransactionCommand(
                outageAccountId, "EXT-4", TransactionDirection.DEBIT, new BigDecimal("5.00"), "USD", T0, "FEE")));
    }

    @Test
    void listsSummarizesAndEnforcesAccessPolicyHook() {
        UUID accountId = UUID.randomUUID();
        var snapshot = new AccountSnapshot(accountId, UUID.randomUUID(), "USD", "OPEN");
        Transaction tx = Transaction.record(
                new TransactionId(UUID.randomUUID()),
                new AccountRef(accountId),
                new ExternalRef("EXT-10"),
                TransactionDirection.CREDIT,
                new MoneyAmount(new BigDecimal("100.00")),
                new CurrencyCode("USD"),
                T0,
                new TransactionCategory("PAYROLL"));

        var service = new TransactionService(repository, accountLookup, ALLOW_ALL);
        when(accountLookup.findById(accountId)).thenReturn(Optional.of(snapshot));
        when(repository.findById(tx.getId())).thenReturn(Optional.of(tx));
        when(repository.list(any())).thenReturn(new PageResult<>(List.of(tx), 1, 0, 20));
        when(repository.summarizeByCurrency(any())).thenReturn(List.of(
                CurrencyAggregate.of(new CurrencyCode("USD"), 1, new BigDecimal("100.00"), BigDecimal.ZERO)));

        assertEquals(tx.getId().value(), service.getById(tx.getId().value()).id());
        assertEquals(1, service.list(new ListTransactionsQuery(
                0, 20, TransactionSort.OCCURRED_AT, true, accountId, T0, T0.plusSeconds(10))).transactions().size());
        assertEquals(new BigDecimal("100.00"), service.summarize(
                new TransactionSummaryQuery(accountId, T0, T0.plusSeconds(10))).currencies().getFirst().netAmount());

        var denyingService = new TransactionService(repository, accountLookup, account -> {
            throw new TransactionAccessDeniedException();
        });
        assertThrows(TransactionAccessDeniedException.class, () -> denyingService.list(
                new ListTransactionsQuery(0, 20, TransactionSort.OCCURRED_AT, true, accountId, null, null)));

        assertThrows(TransactionNotFoundException.class, () -> service.getById(UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> new ListTransactionsQuery(
                0, 101, TransactionSort.OCCURRED_AT, true, accountId, null, null));
        assertThrows(IllegalArgumentException.class, () -> new TransactionSummaryQuery(
                accountId, T0.plusSeconds(10), T0));
    }
}
