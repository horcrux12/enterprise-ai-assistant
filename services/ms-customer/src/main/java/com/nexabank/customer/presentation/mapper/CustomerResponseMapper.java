package com.nexabank.customer.presentation.mapper;

import com.nexabank.customer.application.dto.result.CustomerListResult;
import com.nexabank.customer.application.dto.result.CustomerResult;
import com.nexabank.customer.presentation.response.CustomerListResponse;
import com.nexabank.customer.presentation.response.CustomerResponse;
import com.nexabank.customer.presentation.response.PaginationResponse;

public final class CustomerResponseMapper {
    private CustomerResponseMapper() {}

    public static CustomerResponse toResponse(CustomerResult result) {
        return new CustomerResponse(result.id(), result.customerNumber(), result.fullName(), result.status(),
                result.createdAt(), result.updatedAt(), result.version());
    }

    public static CustomerListResponse toResponse(CustomerListResult result) {
        var page = result.pagination();
        return new CustomerListResponse(result.customers().stream().map(CustomerResponseMapper::toResponse).toList(),
                new PaginationResponse(page.page(), page.size(), page.totalElements(), page.totalPages(),
                        page.hasNext(), page.hasPrevious()));
    }
}
