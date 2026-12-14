package com.nexabank.customer.domain.model;

import com.nexabank.customer.domain.exception.CustomerValidationException;

public record CustomerNumber(String value) {
    public CustomerNumber {
        if (value == null || !value.matches("CUST-[0-9]{10}")) {
            throw new CustomerValidationException("Customer number must match CUST- followed by 10 digits");
        }
    }
}
