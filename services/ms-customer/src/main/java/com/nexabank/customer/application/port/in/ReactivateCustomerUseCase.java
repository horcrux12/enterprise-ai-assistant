package com.nexabank.customer.application.port.in;

import com.nexabank.customer.application.dto.command.ChangeCustomerStatusCommand;
import com.nexabank.customer.application.dto.result.CustomerResult;

public interface ReactivateCustomerUseCase { CustomerResult reactivate(ChangeCustomerStatusCommand command); }
