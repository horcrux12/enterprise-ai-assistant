package com.nexabank.transaction.application.service;

import com.nexabank.transaction.application.dto.command.ImportTransactionBatchCommand;
import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.dto.result.PageMetadata;
import com.nexabank.transaction.application.dto.result.TransactionListResult;
import com.nexabank.transaction.application.dto.result.TransactionResult;
import com.nexabank.transaction.application.dto.result.TransactionSummaryResult;
import com.nexabank.transaction.application.exception.AccountNotFoundException;
import com.nexabank.transaction.application.exception.TransactionNotFoundException;
import com.nexabank.transaction.application.mapper.TransactionResultMapper;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.application.port.out.AccountAccessPolicy;
import com.nexabank.transaction.application.port.out.AccountLookupPort;
import com.nexabank.transaction.application.port.out.TransactionRepository;
import com.nexabank.transaction.domain.exception.TransactionValidationException;
import com.nexabank.transaction.domain.model.AccountRef;
import com.nexabank.transaction.domain.model.CurrencyCode;
import com.nexabank.transaction.domain.model.ExternalRef;
import com.nexabank.transaction.domain.model.MoneyAmount;
import com.nexabank.transaction.domain.model.Transaction;
import com.nexabank.transaction.domain.model.TransactionCategory;
import com.nexabank.transaction.domain.model.TransactionId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class TransactionService implements TransactionUseCases {
    private final TransactionRepository repository;
    private final AccountLookupPort accountLookup;
    private final AccountAccessPolicy accessPolicy;

    @Override
    public TransactionResult importFixture(ImportTransactionCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("ImportTransactionCommand is required");
        }
        Transaction tx = toValidatedTransaction(command);
        AccountSnapshot account = accountLookup.findById(tx.getAccountId().value())
                .orElseThrow(AccountNotFoundException::new);
        validateAccountCurrency(account, tx);
        return TransactionResultMapper.toResult(repository.insertIdempotent(tx));
    }

    @Override
    public BatchImportResult importFixtureBatch(ImportTransactionBatchCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("ImportTransactionBatchCommand is required");
        }
        List<Transaction> transactions = new ArrayList<>(command.items().size());
        Map<UUID, AccountSnapshot> accountCache = new HashMap<>();
        Set<ExternalRef> batchRefs = new HashSet<>();
        for (ImportTransactionCommand item : command.items()) {
            if (item == null) {
                throw new IllegalArgumentException("Batch item must not be null");
            }
            Transaction tx = toValidatedTransaction(item);
            if (!batchRefs.add(tx.getExternalRef())) {
                throw new IllegalArgumentException("Duplicate externalRef within batch: " + tx.getExternalRef().value());
            }
            AccountSnapshot account = accountCache.computeIfAbsent(tx.getAccountId().value(),
                    id -> accountLookup.findById(id).orElseThrow(AccountNotFoundException::new));
            validateAccountCurrency(account, tx);
            transactions.add(tx);
        }
        return repository.insertBatchIdempotent(transactions);
    }

    private static Transaction toValidatedTransaction(ImportTransactionCommand command) {
        return Transaction.record(
                new TransactionId(UUID.randomUUID()),
                new AccountRef(command.accountId()),
                new ExternalRef(command.externalRef()),
                command.direction(),
                new MoneyAmount(command.amount()),
                new CurrencyCode(command.currency()),
                command.occurredAt(),
                new TransactionCategory(command.category()));
    }

    private static void validateAccountCurrency(AccountSnapshot account, Transaction tx) {
        CurrencyCode accountCurrency = new CurrencyCode(account.currency());
        if (!accountCurrency.equals(tx.getCurrency())) {
            throw new TransactionValidationException("Transaction currency does not match account currency");
        }
    }

    @Override
    public TransactionResult getById(UUID id) {
        Transaction tx = repository.findById(new TransactionId(id))
                .orElseThrow(TransactionNotFoundException::new);
        AccountSnapshot account = accountLookup.findById(tx.getAccountId().value())
                .orElseThrow(AccountNotFoundException::new);
        accessPolicy.checkReadAccess(account);
        return TransactionResultMapper.toResult(tx);
    }

    @Override
    public TransactionListResult list(ListTransactionsQuery query) {
        AccountSnapshot account = accountLookup.findById(query.accountId())
                .orElseThrow(AccountNotFoundException::new);
        accessPolicy.checkReadAccess(account);
        var page = repository.list(query);
        return new TransactionListResult(
                page.items().stream().map(TransactionResultMapper::toResult).toList(),
                PageMetadata.of(page.totalElements(), page.page(), page.size()));
    }

    @Override
    public TransactionSummaryResult summarize(TransactionSummaryQuery query) {
        AccountSnapshot account = accountLookup.findById(query.accountId())
                .orElseThrow(AccountNotFoundException::new);
        accessPolicy.checkReadAccess(account);
        var aggregates = repository.summarizeByCurrency(query).stream()
                .map(TransactionResultMapper::toResult)
                .toList();
        return new TransactionSummaryResult(query.accountId(), query.from(), query.to(), aggregates);
    }
}
