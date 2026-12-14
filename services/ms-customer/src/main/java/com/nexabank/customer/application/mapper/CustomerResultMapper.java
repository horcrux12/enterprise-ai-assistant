package com.nexabank.customer.application.mapper;

import com.nexabank.customer.application.dto.result.CustomerResult;
import com.nexabank.customer.domain.model.Customer;

public final class CustomerResultMapper {
    private CustomerResultMapper() {}

    public static CustomerResult toResult(Customer customer) {
        return new CustomerResult(customer.getId().value(), customer.getCustomerNumber().value(),
                customer.getFullName(), customer.getStatus(), customer.getCreatedAt(),
                customer.getUpdatedAt(), customer.getVersion());
    }
}
