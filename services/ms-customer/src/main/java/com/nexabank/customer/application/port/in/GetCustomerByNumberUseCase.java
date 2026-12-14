package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.result.CustomerResult;

public interface GetCustomerByNumberUseCase { CustomerResult getByNumber(String number); }
