package com.nexabank.account.application.dto.result;

import java.util.List;

public record AccountListResult(List<AccountResult> accounts, PageMetadata pagination) {
    public AccountListResult {
        accounts = List.copyOf(accounts);
    }
}
