package com.nexabank.account.infrastructure.persistence.repository;

import com.nexabank.account.infrastructure.persistence.entity.AccountJpaEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, UUID>, JpaSpecificationExecutor<AccountJpaEntity> {}
