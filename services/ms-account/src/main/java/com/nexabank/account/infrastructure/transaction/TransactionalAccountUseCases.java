package com.nexabank.account.infrastructure.transaction;

import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.AccountListResult;
import com.nexabank.account.application.dto.result.AccountResult;
import com.nexabank.account.application.port.in.AccountUseCases;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
public final class TransactionalAccountUseCases implements AccountUseCases {
    private final AccountUseCases delegate;
    private final TransactionTemplate write;
    private final TransactionTemplate read;

    @Override
    public AccountResult open(OpenAccountCommand command) {
        return write.execute(status -> delegate.open(command));
    }

    @Override
    public AccountResult getById(UUID id) {
        return read.execute(status -> delegate.getById(id));
    }

    @Override
    public AccountListResult list(ListAccountsQuery query) {
        return read.execute(status -> delegate.list(query));
    }

    @Override
    public AccountResult close(CloseAccountCommand command) {
        return write.execute(status -> delegate.close(command));
    }
}
