package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.util.Locale;
import java.util.regex.Pattern;

public record CurrencyCode(String value) {
    private static final Pattern FORMAT = Pattern.compile("^[A-Z]{3}$");

    public CurrencyCode {
        if (value == null) throw new TransactionValidationException("Currency is required");
        String normalized = value.strip().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(normalized).matches()) {
            throw new TransactionValidationException("Currency must be a 3-letter ISO code");
        }
        value = normalized;
    }
}
