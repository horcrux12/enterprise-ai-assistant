package com.nexabank.customer.application.port.out;

import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.PageResult;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import java.util.Optional;

public interface CustomerRepository {
    Customer create(Customer customer);
    Optional<Customer> findById(CustomerId id);
    Optional<Customer> findByNumber(CustomerNumber number);
    PageResult<Customer> list(ListCustomersQuery query);
    Customer update(Customer customer);
}
