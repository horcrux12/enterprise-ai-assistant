package com.nexabank.transaction.application.dto.result;

import java.util.List;

public record TransactionListResult(List<TransactionResult> transactions, PageMetadata pagination) {
    public TransactionListResult {
        transactions = List.copyOf(transactions);
    }
}
