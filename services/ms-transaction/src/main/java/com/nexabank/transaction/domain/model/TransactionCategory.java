package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;

public record TransactionCategory(String value) {
    public TransactionCategory {
        if (value == null || value.isBlank()) {
            throw new TransactionValidationException("Category is required");
        }
        String normalized = value.strip();
        if (normalized.length() > 64) {
            throw new TransactionValidationException("Category must be at most 64 characters");
        }
        value = normalized;
    }
}
