package com.nexabank.customer.application.port.in;

public interface CustomerUseCases extends RegisterCustomerUseCase, GetCustomerUseCase,
        GetCustomerByNumberUseCase, ListCustomersUseCase, UpdateCustomerUseCase,
        DeactivateCustomerUseCase, ReactivateCustomerUseCase {}
