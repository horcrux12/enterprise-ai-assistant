package com.nexabank.customer.application.dto.result;

import java.util.List;

public record CustomerListResult(List<CustomerResult> customers, PageMetadata pagination) {
    public CustomerListResult { customers = List.copyOf(customers); }
}
