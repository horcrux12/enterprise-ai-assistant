package com.nexabank.account.application.mapper;

import com.nexabank.account.application.dto.result.AccountResult;
import com.nexabank.account.domain.model.Account;

public final class AccountResultMapper {
    private AccountResultMapper() {}

    public static AccountResult toResult(Account account) {
        return new AccountResult(
                account.getId().value(),
                account.getAccountNumber().value(),
                account.getCustomerId().value(),
                account.getCurrency().value(),
                account.getStatus(),
                account.getOpenedAt(),
                account.getUpdatedAt(),
                account.getVersion());
    }
}
