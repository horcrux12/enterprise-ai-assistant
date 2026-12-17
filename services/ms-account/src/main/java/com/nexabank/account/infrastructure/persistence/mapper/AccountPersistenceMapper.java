package com.nexabank.account.infrastructure.persistence.mapper;

import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import com.nexabank.account.domain.model.AccountNumber;
import com.nexabank.account.domain.model.CurrencyCode;
import com.nexabank.account.domain.model.CustomerRef;
import com.nexabank.account.infrastructure.persistence.entity.AccountJpaEntity;

public final class AccountPersistenceMapper {
    private AccountPersistenceMapper() {}

    public static AccountJpaEntity toNewEntity(Account account) {
        return new AccountJpaEntity(
                account.getId().value(),
                account.getAccountNumber().value(),
                account.getCustomerId().value(),
                account.getCurrency().value(),
                account.getStatus(),
                account.getOpenedAt(),
                account.getUpdatedAt(),
                null);
    }

    public static Account toDomain(AccountJpaEntity entity) {
        return Account.restore(
                new AccountId(entity.getId()),
                new AccountNumber(entity.getAccountNumber()),
                new CustomerRef(entity.getCustomerId()),
                new CurrencyCode(entity.getCurrency()),
                entity.getStatus(),
                entity.getOpenedAt(),
                entity.getUpdatedAt(),
                entity.getVersion());
    }
}
