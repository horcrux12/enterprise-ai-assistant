package com.nexabank.transaction.application.dto.result;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransactionSummaryResult(UUID accountId, Instant from, Instant to,
                                       List<CurrencySummaryResult> currencies) {
    public TransactionSummaryResult {
        currencies = List.copyOf(currencies);
    }
}
