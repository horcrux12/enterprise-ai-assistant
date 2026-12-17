package com.nexabank.account.domain.model;

import com.nexabank.account.domain.exception.AccountValidationException;
import java.util.UUID;

public record CustomerRef(UUID value) {
    public CustomerRef {
        if (value == null) throw new AccountValidationException("Customer ID is required");
    }
}
