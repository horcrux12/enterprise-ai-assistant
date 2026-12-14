package com.nexabank.customer.presentation.response;

import java.util.List;

public record CustomerListResponse(List<CustomerResponse> customers, PaginationResponse pagination) {}
