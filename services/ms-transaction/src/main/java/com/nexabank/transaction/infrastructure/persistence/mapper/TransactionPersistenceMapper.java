package com.nexabank.transaction.infrastructure.persistence.mapper;

import com.nexabank.transaction.domain.model.AccountRef;
import com.nexabank.transaction.domain.model.CurrencyCode;
import com.nexabank.transaction.domain.model.ExternalRef;
import com.nexabank.transaction.domain.model.MoneyAmount;
import com.nexabank.transaction.domain.model.Transaction;
import com.nexabank.transaction.domain.model.TransactionCategory;
import com.nexabank.transaction.domain.model.TransactionId;
import com.nexabank.transaction.infrastructure.persistence.entity.TransactionJpaEntity;

public final class TransactionPersistenceMapper {
    private TransactionPersistenceMapper() {}

    public static TransactionJpaEntity toEntity(Transaction tx) {
        return new TransactionJpaEntity(
                tx.getId().value(),
                tx.getAccountId().value(),
                tx.getExternalRef().value(),
                tx.getDirection(),
                tx.getAmount().value(),
                tx.getCurrency().value(),
                tx.getOccurredAt(),
                tx.getCategory().value());
    }

    public static Transaction toDomain(TransactionJpaEntity entity) {
        return Transaction.record(
                new TransactionId(entity.getId()),
                new AccountRef(entity.getAccountId()),
                new ExternalRef(entity.getExternalRef()),
                entity.getDirection(),
                new MoneyAmount(entity.getAmount()),
                new CurrencyCode(entity.getCurrency()),
                entity.getOccurredAt(),
                new TransactionCategory(entity.getCategory()));
    }
}
