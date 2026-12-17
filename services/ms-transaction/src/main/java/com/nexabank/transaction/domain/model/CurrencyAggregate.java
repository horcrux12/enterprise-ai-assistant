package com.nexabank.transaction.domain.model;

import com.nexabank.transaction.domain.exception.TransactionValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record CurrencyAggregate(CurrencyCode currency, long count, BigDecimal totalCredit,
                                BigDecimal totalDebit, BigDecimal netAmount) {
    public CurrencyAggregate {
        if (currency == null || count < 0 || totalCredit == null || totalDebit == null || netAmount == null) {
            throw new TransactionValidationException("Invalid currency aggregate");
        }
        totalCredit = totalCredit.setScale(2, RoundingMode.UNNECESSARY);
        totalDebit = totalDebit.setScale(2, RoundingMode.UNNECESSARY);
        netAmount = netAmount.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static CurrencyAggregate of(CurrencyCode currency, long count, BigDecimal credit, BigDecimal debit) {
        BigDecimal c = (credit == null ? BigDecimal.ZERO : credit).setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal d = (debit == null ? BigDecimal.ZERO : debit).setScale(2, RoundingMode.UNNECESSARY);
        return new CurrencyAggregate(currency, count, c, d, c.subtract(d));
    }
}
