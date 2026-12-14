package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.result.CustomerResult;

public interface RegisterCustomerUseCase { CustomerResult register(RegisterCustomerCommand command); }
