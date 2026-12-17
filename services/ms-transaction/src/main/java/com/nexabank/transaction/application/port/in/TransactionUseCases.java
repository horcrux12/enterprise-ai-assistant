package com.nexabank.transaction.application.port.in;

import com.nexabank.transaction.application.dto.command.ImportTransactionBatchCommand;
import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.dto.result.TransactionListResult;
import com.nexabank.transaction.application.dto.result.TransactionResult;
import com.nexabank.transaction.application.dto.result.TransactionSummaryResult;
import java.util.UUID;

public interface TransactionUseCases {
    TransactionResult importFixture(ImportTransactionCommand command);

    BatchImportResult importFixtureBatch(ImportTransactionBatchCommand command);

    TransactionResult getById(UUID id);

    TransactionListResult list(ListTransactionsQuery query);

    TransactionSummaryResult summarize(TransactionSummaryQuery query);
}
