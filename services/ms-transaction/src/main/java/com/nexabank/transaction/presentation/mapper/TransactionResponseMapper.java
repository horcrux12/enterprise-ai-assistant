package com.nexabank.transaction.presentation.mapper;

import com.nexabank.transaction.application.dto.result.CurrencySummaryResult;
import com.nexabank.transaction.application.dto.result.TransactionListResult;
import com.nexabank.transaction.application.dto.result.TransactionResult;
import com.nexabank.transaction.application.dto.result.TransactionSummaryResult;
import com.nexabank.transaction.presentation.response.CurrencySummaryResponse;
import com.nexabank.transaction.presentation.response.PaginationResponse;
import com.nexabank.transaction.presentation.response.TransactionListResponse;
import com.nexabank.transaction.presentation.response.TransactionResponse;
import com.nexabank.transaction.presentation.response.TransactionSummaryResponse;

public final class TransactionResponseMapper {
    private TransactionResponseMapper() {}

    public static TransactionResponse toResponse(TransactionResult result) {
        return new TransactionResponse(
                result.id(),
                result.accountId(),
                result.externalRef(),
                result.direction(),
                result.amount(),
                result.currency(),
                result.occurredAt(),
                result.category());
    }

    public static TransactionListResponse toResponse(TransactionListResult result) {
        var page = result.pagination();
        return new TransactionListResponse(
                result.transactions().stream().map(TransactionResponseMapper::toResponse).toList(),
                new PaginationResponse(page.page(), page.size(), page.totalElements(),
                        page.totalPages(), page.hasNext(), page.hasPrevious()));
    }

    public static TransactionSummaryResponse toResponse(TransactionSummaryResult result) {
        return new TransactionSummaryResponse(
                result.accountId(),
                result.from(),
                result.to(),
                result.currencies().stream().map(TransactionResponseMapper::toResponse).toList());
    }

    private static CurrencySummaryResponse toResponse(CurrencySummaryResult result) {
        return new CurrencySummaryResponse(
                result.currency(),
                result.count(),
                result.totalCredit(),
                result.totalDebit(),
                result.netAmount());
    }
}
