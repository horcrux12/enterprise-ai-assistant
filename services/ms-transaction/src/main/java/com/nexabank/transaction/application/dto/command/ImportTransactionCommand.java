package com.nexabank.transaction.application.dto.command;

import com.nexabank.transaction.domain.model.TransactionDirection;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ImportTransactionCommand(
        UUID accountId,
        String externalRef,
        TransactionDirection direction,
        BigDecimal amount,
        String currency,
        Instant occurredAt,
        String category) {}
