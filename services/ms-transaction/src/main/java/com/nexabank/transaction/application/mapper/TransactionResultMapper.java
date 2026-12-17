package com.nexabank.transaction.application.mapper;

import com.nexabank.transaction.application.dto.result.CurrencySummaryResult;
import com.nexabank.transaction.application.dto.result.TransactionResult;
import com.nexabank.transaction.domain.model.CurrencyAggregate;
import com.nexabank.transaction.domain.model.Transaction;

public final class TransactionResultMapper {
    private TransactionResultMapper() {}

    public static TransactionResult toResult(Transaction tx) {
        return new TransactionResult(
                tx.getId().value(),
                tx.getAccountId().value(),
                tx.getExternalRef().value(),
                tx.getDirection(),
                tx.getAmount().value(),
                tx.getCurrency().value(),
                tx.getOccurredAt(),
                tx.getCategory().value());
    }

    public static CurrencySummaryResult toResult(CurrencyAggregate aggregate) {
        return new CurrencySummaryResult(
                aggregate.currency().value(),
                aggregate.count(),
                aggregate.totalCredit(),
                aggregate.totalDebit(),
                aggregate.netAmount());
    }
}
