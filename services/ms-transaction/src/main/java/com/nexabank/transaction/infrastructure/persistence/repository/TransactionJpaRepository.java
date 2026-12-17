package com.nexabank.transaction.infrastructure.persistence.repository;

import com.nexabank.transaction.infrastructure.persistence.entity.TransactionJpaEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransactionJpaRepository
        extends JpaRepository<TransactionJpaEntity, UUID>, JpaSpecificationExecutor<TransactionJpaEntity> {
    Optional<TransactionJpaEntity> findByExternalRef(String externalRef);

    List<TransactionJpaEntity> findByExternalRefIn(Collection<String> externalRefs);
}
