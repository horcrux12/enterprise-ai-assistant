package com.nexabank.account.application.port.in;

import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.AccountListResult;
import com.nexabank.account.application.dto.result.AccountResult;
import java.util.UUID;

public interface AccountUseCases {
    AccountResult open(OpenAccountCommand command);

    AccountResult getById(UUID id);

    AccountListResult list(ListAccountsQuery query);

    AccountResult close(CloseAccountCommand command);
}
