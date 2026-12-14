package com.nexabank.customer.infrastructure.persistence.adapter;

import com.nexabank.customer.application.dto.query.CustomerSort;
import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.dto.result.PageResult;
import com.nexabank.customer.application.exception.ConcurrentCustomerModificationException;
import com.nexabank.customer.application.exception.CustomerNotFoundException;
import com.nexabank.customer.application.exception.CustomerNumberConflictException;
import com.nexabank.customer.application.port.out.CustomerRepository;
import com.nexabank.customer.domain.model.Customer;
import com.nexabank.customer.domain.model.CustomerId;
import com.nexabank.customer.domain.model.CustomerNumber;
import com.nexabank.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import com.nexabank.customer.infrastructure.persistence.mapper.CustomerPersistenceMapper;
import com.nexabank.customer.infrastructure.persistence.repository.CustomerJpaRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerRepository {
    private final CustomerJpaRepository repository;

    @Override
    public Customer create(Customer customer) {
        try {
            return CustomerPersistenceMapper.toDomain(repository.saveAndFlush(
                    CustomerPersistenceMapper.toNewEntity(customer)));
        } catch (DataIntegrityViolationException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                        && "customers_customer_number_key".equals(violation.getConstraintName())) {
                    throw new CustomerNumberConflictException();
                }
            }
            throw ex;
        }
    }

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return repository.findById(id.value()).map(CustomerPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Customer> findByNumber(CustomerNumber number) {
        return repository.findByCustomerNumber(number.value()).map(CustomerPersistenceMapper::toDomain);
    }

    @Override
    public PageResult<Customer> list(ListCustomersQuery query) {
        Specification<CustomerJpaEntity> spec = (root, ignored, cb) -> cb.conjunction();
        if (query.fullName() != null && !query.fullName().isBlank()) {
            String pattern = "%" + escapeLike(query.fullName().strip().toLowerCase(java.util.Locale.ROOT)) + "%";
            spec = spec.and((root, ignored, cb) -> cb.like(cb.lower(root.get("fullName")), pattern, '\\'));
        }
        if (query.customerNumber() != null && !query.customerNumber().isBlank()) {
            spec = spec.and((root, ignored, cb) -> cb.equal(root.get("customerNumber"), query.customerNumber().strip()));
        }
        if (query.status() != null) {
            spec = spec.and((root, ignored, cb) -> cb.equal(root.get("status"), query.status()));
        }
        String field = switch (query.sort()) {
            case CREATED_AT -> "createdAt";
            case FULL_NAME -> "fullName";
            case CUSTOMER_NUMBER -> "customerNumber";
            case STATUS -> "status";
        };
        Sort.Direction direction = query.descending() ? Sort.Direction.DESC : Sort.Direction.ASC;
        var sort = Sort.by(new Sort.Order(direction, field), new Sort.Order(Sort.Direction.ASC, "id"));
        var page = repository.findAll(spec, PageRequest.of(query.page(), query.size(), sort));
        return new PageResult<>(page.getContent().stream().map(CustomerPersistenceMapper::toDomain).toList(),
                page.getTotalElements(), query.page(), query.size());
    }

    @Override
    public Customer update(Customer customer) {
        CustomerJpaEntity entity = repository.findById(customer.getId().value())
                .orElseThrow(CustomerNotFoundException::new);
        if (entity.getVersion() != customer.getVersion()) throw new ConcurrentCustomerModificationException();
        entity.apply(customer.getFullName(), customer.getStatus(), customer.getUpdatedAt());
        return CustomerPersistenceMapper.toDomain(repository.saveAndFlush(entity));
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
