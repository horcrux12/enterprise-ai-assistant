package com.nexabank.account.domain.model;

import com.nexabank.account.domain.exception.AccountValidationException;
import java.util.UUID;

public record AccountId(UUID value) {
    public AccountId {
        if (value == null) throw new AccountValidationException("Account ID is required");
    }
}
