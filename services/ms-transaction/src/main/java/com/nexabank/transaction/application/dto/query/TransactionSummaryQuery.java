package com.nexabank.transaction.application.dto.query;

import java.time.Instant;
import java.util.UUID;

public record TransactionSummaryQuery(UUID accountId, Instant from, Instant to) {
    public TransactionSummaryQuery {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID is required");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Start timestamp must not be after end timestamp");
        }
    }
}
