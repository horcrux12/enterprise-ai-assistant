package com.nexabank.transaction.domain;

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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
    @Test
    void validatesMoneyAmountCurrencyAndRefs() {
        assertEquals(new BigDecimal("10.00"), new MoneyAmount(new BigDecimal("10")).value());
        assertEquals(new BigDecimal("25.50"), new MoneyAmount(new BigDecimal("25.5")).value());
        assertThrows(TransactionValidationException.class, () -> new MoneyAmount(null));
        assertThrows(TransactionValidationException.class, () -> new MoneyAmount(BigDecimal.ZERO));
        assertThrows(TransactionValidationException.class, () -> new MoneyAmount(new BigDecimal("-1.00")));
        assertThrows(TransactionValidationException.class, () -> new MoneyAmount(new BigDecimal("10.123")));

        assertEquals("IDR", new CurrencyCode(" idr ").value());
        assertThrows(TransactionValidationException.class, () -> new CurrencyCode("US"));
        assertThrows(TransactionValidationException.class, () -> new ExternalRef(" "));
        assertThrows(TransactionValidationException.class, () -> new TransactionCategory(" "));
    }

    @Test
    void computesExactCurrencyAggregateAndMatchesPayloads() {
        var agg = CurrencyAggregate.of(
                new CurrencyCode("USD"),
                3L,
                new BigDecimal("125.35"),
                new BigDecimal("40.15"));
        assertEquals(new BigDecimal("85.20"), agg.netAmount());

        UUID accountId = UUID.randomUUID();
        Instant t0 = Instant.parse("2026-02-01T00:00:00Z");
        Transaction a = Transaction.record(
                new TransactionId(UUID.randomUUID()),
                new AccountRef(accountId),
                new ExternalRef("EXT-001"),
                TransactionDirection.CREDIT,
                new MoneyAmount(new BigDecimal("10.50")),
                new CurrencyCode("USD"),
                t0,
                new TransactionCategory("PAYROLL"));
        Transaction b = Transaction.record(
                new TransactionId(UUID.randomUUID()),
                new AccountRef(accountId),
                new ExternalRef("EXT-001"),
                TransactionDirection.CREDIT,
                new MoneyAmount(new BigDecimal("10.5")),
                new CurrencyCode("usd"),
                t0,
                new TransactionCategory("PAYROLL"));
        assertTrue(a.matchesPayload(b));
    }
}
