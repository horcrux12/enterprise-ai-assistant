package com.nexabank.account.domain;

import com.nexabank.account.domain.exception.AccountStateException;
import com.nexabank.account.domain.exception.AccountValidationException;
import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import com.nexabank.account.domain.model.AccountNumber;
import com.nexabank.account.domain.model.AccountStatus;
import com.nexabank.account.domain.model.CurrencyCode;
import com.nexabank.account.domain.model.CustomerRef;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-01-01T01:00:00Z");

    @Test
    void validatesAccountNumberAndCurrency() {
        assertEquals("ACCT-0000000001", new AccountNumber("  ACCT-0000000001 ").value());
        assertThrows(AccountValidationException.class, () -> new AccountNumber(null));
        assertThrows(AccountValidationException.class, () -> new AccountNumber("CUST-0000000001"));
        assertThrows(AccountValidationException.class, () -> new AccountNumber("ACCT-123"));

        assertEquals("USD", new CurrencyCode(" usd ").value());
        assertThrows(AccountValidationException.class, () -> new CurrencyCode(null));
        assertThrows(AccountValidationException.class, () -> new CurrencyCode("US"));
        assertThrows(AccountValidationException.class, () -> new CurrencyCode("12A"));
    }

    @Test
    void opensAndClosesAccountOnceWithValidTimestamps() {
        Account account = Account.open(
                new AccountId(UUID.randomUUID()),
                new AccountNumber("ACCT-0000000001"),
                new CustomerRef(UUID.randomUUID()),
                new CurrencyCode("idr"),
                T0);
        assertEquals(AccountStatus.OPEN, account.getStatus());
        assertEquals("IDR", account.getCurrency().value());
        assertEquals(T0, account.getOpenedAt());
        assertEquals(T0, account.getUpdatedAt());
        assertEquals(0L, account.getVersion());

        account.close(T1);
        assertEquals(AccountStatus.CLOSED, account.getStatus());
        assertEquals(T1, account.getUpdatedAt());

        assertThrows(AccountStateException.class, () -> account.close(T1.plusSeconds(60)));
    }

    @Test
    void rejectsInvalidTimestampsAndRestoreVersion() {
        var id = new AccountId(UUID.randomUUID());
        var number = new AccountNumber("ACCT-0000000002");
        var customerId = new CustomerRef(UUID.randomUUID());
        var currency = new CurrencyCode("SGD");
        Account open = Account.open(id, number, customerId, currency, T1);
        assertThrows(AccountValidationException.class, () -> open.close(T0));
        assertThrows(AccountValidationException.class, () -> open.close(null));
        assertThrows(AccountValidationException.class, () -> Account.restore(
                id, number, customerId, currency, AccountStatus.OPEN, T1, T0, 0L));
        assertThrows(AccountValidationException.class, () -> Account.restore(
                id, number, customerId, currency, AccountStatus.OPEN, T0, T1, -1L));
    }
}
