package com.nexabank.transaction.application.dto.result;

import com.nexabank.transaction.domain.model.TransactionDirection;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResult(
        UUID id,
        UUID accountId,
        String externalRef,
        TransactionDirection direction,
        BigDecimal amount,
        String currency,
        Instant occurredAt,
        String category) {}
