package com.nexabank.account.application.port.out;

import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.PageResult;
import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import java.util.Optional;

public interface AccountRepository {
    Account create(Account account);

    Optional<Account> findById(AccountId id);

    PageResult<Account> list(ListAccountsQuery query);

    Account update(Account account);
}
