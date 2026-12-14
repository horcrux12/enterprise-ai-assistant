package com.nexabank.customer.domain.model;

import com.nexabank.customer.domain.exception.CustomerValidationException;
import java.util.UUID;

public record CustomerId(UUID value) {
    public CustomerId {
        if (value == null) throw new CustomerValidationException("Customer ID is required");
    }
}
