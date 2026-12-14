package com.nexabank.customer.infrastructure.persistence.repository;

import com.nexabank.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, UUID>,
        JpaSpecificationExecutor<CustomerJpaEntity> {
    Optional<CustomerJpaEntity> findByCustomerNumber(String customerNumber);
}
