package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.time.Instant;
import lombok.Getter;

@Getter
public final class Transaction {
    private final TransactionId id;
    private final AccountRef accountId;
    private final ExternalRef externalRef;
    private final TransactionDirection direction;
    private final MoneyAmount amount;
    private final CurrencyCode currency;
    private final Instant occurredAt;
    private final TransactionCategory category;

    private Transaction(TransactionId id, AccountRef accountId, ExternalRef externalRef,
                        TransactionDirection direction, MoneyAmount amount, CurrencyCode currency,
                        Instant occurredAt, TransactionCategory category) {
        if (id == null || accountId == null || externalRef == null || direction == null
                || amount == null || currency == null || occurredAt == null || category == null) {
            throw new TransactionValidationException("Invalid transaction state");
        }
        this.id = id;
        this.accountId = accountId;
        this.externalRef = externalRef;
        this.direction = direction;
        this.amount = amount;
        this.currency = currency;
        this.occurredAt = occurredAt;
        this.category = category;
    }

    public static Transaction record(TransactionId id, AccountRef accountId, ExternalRef externalRef,
                                     TransactionDirection direction, MoneyAmount amount, CurrencyCode currency,
                                     Instant occurredAt, TransactionCategory category) {
        return new Transaction(id, accountId, externalRef, direction, amount, currency, occurredAt, category);
    }

    public boolean matchesPayload(Transaction other) {
        return accountId.equals(other.accountId)
                && externalRef.equals(other.externalRef)
                && direction == other.direction
                && amount.value().compareTo(other.amount.value()) == 0
                && currency.equals(other.currency)
                && occurredAt.equals(other.occurredAt)
                && category.equals(other.category);
    }
}
