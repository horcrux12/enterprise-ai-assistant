package com.nexabank.transaction.infrastructure.transaction;

import com.nexabank.transaction.application.dto.command.ImportTransactionBatchCommand;
import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.dto.result.TransactionListResult;
import com.nexabank.transaction.application.dto.result.TransactionResult;
import com.nexabank.transaction.application.dto.result.TransactionSummaryResult;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
public final class TransactionalTransactionUseCases implements TransactionUseCases {
    private final TransactionUseCases delegate;
    private final TransactionTemplate write;
    private final TransactionTemplate read;

    @Override
    public TransactionResult importFixture(ImportTransactionCommand command) {
        return write.execute(status -> delegate.importFixture(command));
    }

    @Override
    public BatchImportResult importFixtureBatch(ImportTransactionBatchCommand command) {
        return write.execute(status -> delegate.importFixtureBatch(command));
    }

    @Override
    public TransactionResult getById(UUID id) {
        return read.execute(status -> delegate.getById(id));
    }

    @Override
    public TransactionListResult list(ListTransactionsQuery query) {
        return read.execute(status -> delegate.list(query));
    }

    @Override
    public TransactionSummaryResult summarize(TransactionSummaryQuery query) {
        return read.execute(status -> delegate.summarize(query));
    }
}
