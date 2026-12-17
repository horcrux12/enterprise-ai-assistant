package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.util.UUID;

public record TransactionId(UUID value) {
    public TransactionId {
        if (value == null) throw new TransactionValidationException("Transaction ID is required");
    }
}
