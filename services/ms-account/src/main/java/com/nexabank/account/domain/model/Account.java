package com.nexabank.account.domain.model;

import com.nexabank.account.domain.exception.AccountStateException;
import com.nexabank.account.domain.exception.AccountValidationException;
import java.time.Instant;
import lombok.Getter;

@Getter
public final class Account {
    private final AccountId id;
    private final AccountNumber accountNumber;
    private final CustomerRef customerId;
    private final CurrencyCode currency;
    private AccountStatus status;
    private final Instant openedAt;
    private Instant updatedAt;
    private final long version;

    private Account(AccountId id, AccountNumber accountNumber, CustomerRef customerId, CurrencyCode currency,
                    AccountStatus status, Instant openedAt, Instant updatedAt, long version) {
        if (id == null || accountNumber == null || customerId == null || currency == null
                || status == null || openedAt == null || updatedAt == null
                || updatedAt.isBefore(openedAt) || version < 0) {
            throw new AccountValidationException("Invalid account state");
        }
        this.id = id;
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.currency = currency;
        this.status = status;
        this.openedAt = openedAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Account open(AccountId id, AccountNumber number, CustomerRef customerId,
                               CurrencyCode currency, Instant now) {
        return new Account(id, number, customerId, currency, AccountStatus.OPEN, now, now, 0);
    }

    public static Account restore(AccountId id, AccountNumber number, CustomerRef customerId, CurrencyCode currency,
                                  AccountStatus status, Instant openedAt, Instant updatedAt, long version) {
        return new Account(id, number, customerId, currency, status, openedAt, updatedAt, version);
    }

    public void close(Instant now) {
        if (status == AccountStatus.CLOSED) {
            throw new AccountStateException("Account is already closed");
        }
        if (now == null || now.isBefore(openedAt)) {
            throw new AccountValidationException("Invalid close time");
        }
        this.status = AccountStatus.CLOSED;
        this.updatedAt = now;
    }
}
