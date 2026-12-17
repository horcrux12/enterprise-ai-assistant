package com.nexabank.account.presentation.response;

import java.util.List;

public record AccountListResponse(List<AccountResponse> accounts, PaginationResponse pagination) {}
