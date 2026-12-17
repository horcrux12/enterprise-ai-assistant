package com.nexabank.transaction.presentation.response;

import com.nexabank.transaction.domain.model.TransactionDirection;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID accountId,
        String externalRef,
        TransactionDirection direction,
        BigDecimal amount,
        String currency,
        Instant occurredAt,
        String category) {}
