package com.nexabank.transaction.presentation.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TransactionSummaryResponse(UUID accountId, Instant from, Instant to,
                                         List<CurrencySummaryResponse> currencies) {}
