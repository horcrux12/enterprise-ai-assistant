package com.nexabank.account.infrastructure.persistence.adapter;

import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.dto.result.PageResult;
import com.nexabank.account.application.exception.AccountNotFoundException;
import com.nexabank.account.application.exception.AccountNumberConflictException;
import com.nexabank.account.application.exception.ConcurrentAccountModificationException;
import com.nexabank.account.application.port.out.AccountRepository;
import com.nexabank.account.domain.model.Account;
import com.nexabank.account.domain.model.AccountId;
import com.nexabank.account.infrastructure.persistence.entity.AccountJpaEntity;
import com.nexabank.account.infrastructure.persistence.mapper.AccountPersistenceMapper;
import com.nexabank.account.infrastructure.persistence.repository.AccountJpaRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountRepository {
    private final AccountJpaRepository repository;

    @Override
    public Account create(Account account) {
        try {
            return AccountPersistenceMapper.toDomain(
                    repository.saveAndFlush(AccountPersistenceMapper.toNewEntity(account)));
        } catch (DataIntegrityViolationException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && "accounts_account_number_key".equals(violation.getConstraintName())) {
                    throw new AccountNumberConflictException();
                }
            }
            throw ex;
        }
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return repository.findById(id.value()).map(AccountPersistenceMapper::toDomain);
    }

    @Override
    public PageResult<Account> list(ListAccountsQuery query) {
        Specification<AccountJpaEntity> spec = (root, ignored, cb) -> cb.conjunction();
        if (query.customerId() != null) {
            spec = spec.and((root, ignored, cb) -> cb.equal(root.get("customerId"), query.customerId()));
        }
        if (query.status() != null) {
            spec = spec.and((root, ignored, cb) -> cb.equal(root.get("status"), query.status()));
        }
        String field = switch (query.sort()) {
            case OPENED_AT -> "openedAt";
            case ACCOUNT_NUMBER -> "accountNumber";
            case CURRENCY -> "currency";
            case STATUS -> "status";
        };
        Sort.Direction direction = query.descending() ? Sort.Direction.DESC : Sort.Direction.ASC;
        var sort = Sort.by(new Sort.Order(direction, field), new Sort.Order(Sort.Direction.ASC, "id"));
        var page = repository.findAll(spec, PageRequest.of(query.page(), query.size(), sort));
        return new PageResult<>(page.getContent().stream().map(AccountPersistenceMapper::toDomain).toList(),
                page.getTotalElements(), query.page(), query.size());
    }

    @Override
    public Account update(Account account) {
        AccountJpaEntity entity = repository.findById(account.getId().value())
                .orElseThrow(AccountNotFoundException::new);
        if (entity.getVersion() != account.getVersion()) {
            throw new ConcurrentAccountModificationException();
        }
        entity.apply(account.getStatus(), account.getUpdatedAt());
        return AccountPersistenceMapper.toDomain(repository.saveAndFlush(entity));
    }
}
