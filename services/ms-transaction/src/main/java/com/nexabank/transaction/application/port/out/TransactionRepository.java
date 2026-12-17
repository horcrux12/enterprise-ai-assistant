package com.nexabank.transaction.application.port.out;

import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.dto.result.PageResult;
import com.nexabank.transaction.domain.model.CurrencyAggregate;
import com.nexabank.transaction.domain.model.ExternalRef;
import com.nexabank.transaction.domain.model.Transaction;
import com.nexabank.transaction.domain.model.TransactionId;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    Transaction insertIdempotent(Transaction transaction);

    BatchImportResult insertBatchIdempotent(List<Transaction> transactions);

    Optional<Transaction> findById(TransactionId id);

    Optional<Transaction> findByExternalRef(ExternalRef externalRef);

    PageResult<Transaction> list(ListTransactionsQuery query);

    List<CurrencyAggregate> summarizeByCurrency(TransactionSummaryQuery query);
}
