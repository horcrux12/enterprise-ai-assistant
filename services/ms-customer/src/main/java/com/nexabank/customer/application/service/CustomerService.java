package com.nexabank.customer.application.service;

import com.nexabank.customer.application.dto.command.ChangeCustomerStatusCommand;
import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.CustomerListResult;
import com.nexabank.customer.application.dto.result.CustomerResult;
import com.nexabank.customer.application.dto.result.PageMetadata;
import com.nexabank.customer.application.exception.ConcurrentCustomerModificationException;
import com.nexabank.customer.application.exception.CustomerNotFoundException;
import com.nexabank.customer.application.mapper.CustomerResultMapper;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import com.nexabank.customer.application.port.out.CustomerNumberGenerator;
import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CustomerService implements CustomerUseCases {
    private final CustomerRepository repository;
    private final CustomerNumberGenerator numberGenerator;
    private final Clock clock;

    @Override
    public CustomerResult register(RegisterCustomerCommand command) {
        Customer customer = Customer.register(new CustomerId(UUID.randomUUID()), numberGenerator.next(),
                command.fullName(), clock.instant());
        return CustomerResultMapper.toResult(repository.create(customer));
    }

    @Override
    public CustomerResult getById(UUID id) {
        return CustomerResultMapper.toResult(repository.findById(new CustomerId(id))
                .orElseThrow(CustomerNotFoundException::new));
    }

    @Override
    public CustomerResult getByNumber(String number) {
        return CustomerResultMapper.toResult(repository.findByNumber(new CustomerNumber(number))
                .orElseThrow(CustomerNotFoundException::new));
    }

    @Override
    public CustomerListResult list(ListCustomersQuery query) {
        var page = repository.list(query);
        return new CustomerListResult(page.items().stream().map(CustomerResultMapper::toResult).toList(),
                PageMetadata.of(page.totalElements(), page.page(), page.size()));
    }

    @Override
    public CustomerResult update(UpdateCustomerCommand command) {
        Customer customer = loadForChange(command.id(), command.expectedVersion());
        customer.rename(command.fullName(), clock.instant());
        return CustomerResultMapper.toResult(repository.update(customer));
    }

    @Override
    public CustomerResult deactivate(ChangeCustomerStatusCommand command) {
        Customer customer = loadForChange(command.id(), command.expectedVersion());
        customer.deactivate(clock.instant());
        return CustomerResultMapper.toResult(repository.update(customer));
    }

    @Override
    public CustomerResult reactivate(ChangeCustomerStatusCommand command) {
        Customer customer = loadForChange(command.id(), command.expectedVersion());
        customer.reactivate(clock.instant());
        return CustomerResultMapper.toResult(repository.update(customer));
    }

    private Customer loadForChange(UUID id, long expectedVersion) {
        if (expectedVersion < 0) throw new IllegalArgumentException("Version must be non-negative");
        Customer customer = repository.findById(new CustomerId(id)).orElseThrow(CustomerNotFoundException::new);
        if (customer.getVersion() != expectedVersion) throw new ConcurrentCustomerModificationException();
        return customer;
    }
}
