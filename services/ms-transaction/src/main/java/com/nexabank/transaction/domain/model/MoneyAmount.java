package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record MoneyAmount(BigDecimal value) {
    public MoneyAmount {
        if (value == null || value.signum() <= 0) {
            throw new TransactionValidationException("Amount must be greater than zero");
        }
        if (value.scale() > 2) {
            throw new TransactionValidationException("Amount must have at most 2 decimal places");
        }
        value = value.setScale(2, RoundingMode.UNNECESSARY);
    }
}
