package com.nexabank.transaction.application.dto.command;

import java.util.List;

public record ImportTransactionBatchCommand(List<ImportTransactionCommand> items) {
    public ImportTransactionBatchCommand {
        if (items == null || items.isEmpty() || items.size() > 1000) {
            throw new IllegalArgumentException("Batch size must be between 1 and 1000");
        }
        items = List.copyOf(items);
    }
}
