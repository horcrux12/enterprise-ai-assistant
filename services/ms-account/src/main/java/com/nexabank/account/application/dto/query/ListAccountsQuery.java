package com.nexabank.account.application.dto.query;

import com.nexabank.account.domain.model.AccountStatus;
import java.util.UUID;

public record ListAccountsQuery(int page, int size, AccountSort sort, boolean descending,
                                UUID customerId, AccountStatus status) {
    public ListAccountsQuery {
        if (page < 0 || size < 1 || size > 100 || sort == null) {
            throw new IllegalArgumentException("Invalid pagination or sort parameters");
        }
    }
}
