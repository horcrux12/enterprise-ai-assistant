package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.dto.result.CustomerResult;

public interface UpdateCustomerUseCase { CustomerResult update(UpdateCustomerCommand command); }
