package com.nexabank.account.presentation.mapper;

import com.nexabank.account.application.dto.result.AccountListResult;
import com.nexabank.account.application.dto.result.AccountResult;
import com.nexabank.account.presentation.response.AccountListResponse;
import com.nexabank.account.presentation.response.AccountResponse;
import com.nexabank.account.presentation.response.PaginationResponse;

public final class AccountResponseMapper {
    private AccountResponseMapper() {}

    public static AccountResponse toResponse(AccountResult result) {
        return new AccountResponse(
                result.id(),
                result.accountNumber(),
                result.customerId(),
                result.currency(),
                result.status(),
                result.openedAt(),
                result.updatedAt(),
                result.version());
    }

    public static AccountListResponse toResponse(AccountListResult result) {
        var page = result.pagination();
        return new AccountListResponse(
                result.accounts().stream().map(AccountResponseMapper::toResponse).toList(),
                new PaginationResponse(page.page(), page.size(), page.totalElements(),
                        page.totalPages(), page.hasNext(), page.hasPrevious()));
    }
}
