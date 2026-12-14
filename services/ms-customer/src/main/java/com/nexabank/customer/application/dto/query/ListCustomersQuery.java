package com.nexabank.customer.application.dto.query;

import com.nexabank.customer.domain.model.CustomerStatus;

public record ListCustomersQuery(int page, int size, CustomerSort sort, boolean descending,
                                 String fullName, String customerNumber, CustomerStatus status) {
    public ListCustomersQuery {
        if (page < 0 || size < 1 || size > 100 || sort == null) {
            throw new IllegalArgumentException("Invalid pagination or sort parameters");
        }
    }
}
