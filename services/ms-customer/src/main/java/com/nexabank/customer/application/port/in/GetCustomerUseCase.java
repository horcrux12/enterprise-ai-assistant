package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.result.CustomerResult;
import java.util.UUID;

public interface GetCustomerUseCase { CustomerResult getById(UUID id); }
