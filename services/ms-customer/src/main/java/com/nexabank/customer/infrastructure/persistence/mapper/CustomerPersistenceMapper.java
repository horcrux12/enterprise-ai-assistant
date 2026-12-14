package com.nexabank.customer.infrastructure.persistence.mapper;

import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import com.nexabank.customer.infrastructure.persistence.entity.CustomerJpaEntity;

public final class CustomerPersistenceMapper {
    private CustomerPersistenceMapper() {}

    public static Customer toDomain(CustomerJpaEntity entity) {
        return Customer.restore(new CustomerId(entity.getId()), new CustomerNumber(entity.getCustomerNumber()),
                entity.getFullName(), entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt(),
                entity.getVersion());
    }

    public static CustomerJpaEntity toNewEntity(Customer customer) {
        return new CustomerJpaEntity(customer.getId().value(), customer.getCustomerNumber().value(),
                customer.getFullName(), customer.getStatus(), customer.getCreatedAt(), customer.getUpdatedAt(), null);
    }
}
