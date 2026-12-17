package com.nexabank.account.domain.model;

import com.nexabank.account.domain.exception.AccountValidationException;
import java.util.regex.Pattern;

public record AccountNumber(String value) {
    private static final Pattern FORMAT = Pattern.compile("^ACCT-[0-9]{10}$");

    public AccountNumber {
        if (value == null) throw new AccountValidationException("Account number is required");
        String normalized = value.strip();
        if (!FORMAT.matcher(normalized).matches()) {
            throw new AccountValidationException("Account number must match ACCT-0000000000");
        }
        value = normalized;
    }
}
