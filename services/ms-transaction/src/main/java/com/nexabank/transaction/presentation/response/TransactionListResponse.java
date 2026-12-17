package com.nexabank.transaction.presentation.response;

import java.util.List;

public record TransactionListResponse(List<TransactionResponse> transactions, PaginationResponse pagination) {}
