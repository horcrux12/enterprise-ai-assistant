package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.util.UUID;

public record AccountRef(UUID value) {
    public AccountRef {
        if (value == null) throw new TransactionValidationException("Account ID is required");
    }
}
