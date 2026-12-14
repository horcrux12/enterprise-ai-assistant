package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.CustomerListResult;

public interface ListCustomersUseCase { CustomerListResult list(ListCustomersQuery query); }
