package com.nexabank.transaction.application.dto.query;

import java.time.Instant;
import java.util.UUID;

public record ListTransactionsQuery(
        int page,
        int size,
        TransactionSort sort,
        boolean descending,
        UUID accountId,
        Instant from,
        Instant to) {
    public ListTransactionsQuery {
        if (page < 0 || size < 1 || size > 100 || sort == null) {
            throw new IllegalArgumentException("Invalid pagination or sort parameters");
        }
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID is required");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Start timestamp must not be after end timestamp");
        }
    }
}
