package com.nexabank.customer.infrastructure.transaction;

import com.nexabank.customer.application.dto.command.ChangeCustomerStatusCommand;
import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.CustomerListResult;
import com.nexabank.customer.application.dto.result.CustomerResult;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
public final class TransactionalCustomerUseCases implements CustomerUseCases {
    private final CustomerUseCases delegate;
    private final TransactionTemplate write;
    private final TransactionTemplate read;

    @Override
    public CustomerResult register(RegisterCustomerCommand command) {
        return write.execute(status -> delegate.register(command));
    }

    @Override
    public CustomerResult getById(UUID id) {
        return read.execute(status -> delegate.getById(id));
    }

    @Override
    public CustomerResult getByNumber(String number) {
        return read.execute(status -> delegate.getByNumber(number));
    }

    @Override
    public CustomerListResult list(ListCustomersQuery query) {
        return read.execute(status -> delegate.list(query));
    }

    @Override
    public CustomerResult update(UpdateCustomerCommand command) {
        return write.execute(status -> delegate.update(command));
    }

    @Override
    public CustomerResult deactivate(ChangeCustomerStatusCommand command) {
        return write.execute(status -> delegate.deactivate(command));
    }

    @Override
    public CustomerResult reactivate(ChangeCustomerStatusCommand command) {
        return write.execute(status -> delegate.reactivate(command));
    }
}
