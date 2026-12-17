package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;

public record ExternalRef(String value) {
    public ExternalRef {
        if (value == null || value.isBlank()) {
            throw new TransactionValidationException("External reference is required");
        }
        String normalized = value.strip();
        if (normalized.length() > 64) {
            throw new TransactionValidationException("External reference must be at most 64 characters");
        }
        value = normalized;
    }
}
