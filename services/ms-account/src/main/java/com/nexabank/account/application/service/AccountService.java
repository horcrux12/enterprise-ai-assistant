package com.nexabank.account.application.service;

import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.AccountListResult;
import com.nexabank.account.application.dto.result.AccountResult;
import com.nexabank.account.application.dto.result.PageMetadata;
import com.nexabank.account.application.exception.AccountNotFoundException;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.exception.CustomerNotFoundException;
import com.nexabank.account.application.mapper.AccountResultMapper;
import com.nexabank.account.application.port.in.AccountUseCases;
import com.nexabank.account.application.port.out.AccountNumberGenerator;
import com.nexabank.account.application.port.out.AccountRepository;
import com.nexabank.account.application.port.out.CustomerLookupPort;
import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import com.nexabank.account.domain.model.CurrencyCode;
import com.nexabank.account.domain.model.CustomerRef;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class AccountService implements AccountUseCases {
    private final AccountRepository repository;
    private final AccountNumberGenerator numberGenerator;
    private final CustomerLookupPort customerLookup;
    private final Clock clock;

    @Override
    public AccountResult open(OpenAccountCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("OpenAccountCommand is required");
        }
        CustomerRef customerRef = new CustomerRef(command.customerId());
        CurrencyCode currency = new CurrencyCode(command.currency());
        if (!customerLookup.exists(customerRef.value())) {
            throw new CustomerNotFoundException();
        }
        Account account = Account.open(new AccountId(UUID.randomUUID()), numberGenerator.next(),
                customerRef, currency, clock.instant());
        return AccountResultMapper.toResult(repository.create(account));
    }

    @Override
    public AccountResult getById(UUID id) {
        return AccountResultMapper.toResult(repository.findById(new AccountId(id))
                .orElseThrow(AccountNotFoundException::new));
    }

    @Override
    public AccountListResult list(ListAccountsQuery query) {
        var page = repository.list(query);
        return new AccountListResult(page.items().stream().map(AccountResultMapper::toResult).toList(),
                PageMetadata.of(page.totalElements(), page.page(), page.size()));
    }

    @Override
    public AccountResult close(CloseAccountCommand command) {
        if (command == null || command.expectedVersion() < 0) {
            throw new IllegalArgumentException("Version must be non-negative");
        }
        Account account = repository.findById(new AccountId(command.id()))
                .orElseThrow(AccountNotFoundException::new);
        if (account.getVersion() != command.expectedVersion()) {
            throw new ConcurrentAccountModificationException();
        }
        account.close(clock.instant());
        return AccountResultMapper.toResult(repository.update(account));
    }
}
