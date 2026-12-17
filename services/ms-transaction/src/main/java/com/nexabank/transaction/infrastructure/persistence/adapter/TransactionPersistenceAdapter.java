package com.nexabank.transaction.infrastructure.persistence.adapter;

import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.dto.result.PageResult;
import com.nexabank.transaction.application.exception.DuplicateExternalRefConflictException;
import com.nexabank.transaction.application.port.out.TransactionRepository;
import com.nexabank.transaction.domain.model.CurrencyAggregate;
import com.nexabank.transaction.domain.model.CurrencyCode;
import com.nexabank.transaction.domain.model.ExternalRef;
import com.nexabank.transaction.domain.model.Transaction;
import com.nexabank.transaction.domain.model.TransactionDirection;
import com.nexabank.transaction.domain.model.TransactionId;
import com.nexabank.transaction.infrastructure.persistence.entity.TransactionJpaEntity;
import com.nexabank.transaction.infrastructure.persistence.mapper.TransactionPersistenceMapper;
import com.nexabank.transaction.infrastructure.persistence.repository.TransactionJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TransactionPersistenceAdapter implements TransactionRepository {
    private final TransactionJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    public Transaction insertIdempotent(Transaction transaction) {
        Optional<Transaction> existing = findByExternalRef(transaction.getExternalRef());
        if (existing.isPresent()) {
            if (existing.get().matchesPayload(transaction)) {
                return existing.get();
            }
            throw new DuplicateExternalRefConflictException();
        }
        try {
            return TransactionPersistenceMapper.toDomain(
                    repository.saveAndFlush(TransactionPersistenceMapper.toEntity(transaction)));
        } catch (DataIntegrityViolationException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && "transactions_external_ref_key".equals(violation.getConstraintName())) {
                    throw new DuplicateExternalRefConflictException();
                }
            }
            throw ex;
        }
    }

    @Override
    public BatchImportResult insertBatchIdempotent(List<Transaction> transactions) {
        List<String> refs = transactions.stream().map(tx -> tx.getExternalRef().value()).toList();
        Map<String, Transaction> existingByRef = new HashMap<>();
        for (TransactionJpaEntity entity : repository.findByExternalRefIn(refs)) {
            existingByRef.put(entity.getExternalRef(), TransactionPersistenceMapper.toDomain(entity));
        }
        List<TransactionJpaEntity> toInsert = new ArrayList<>();
        int skipped = 0;
        for (Transaction tx : transactions) {
            Transaction existing = existingByRef.get(tx.getExternalRef().value());
            if (existing != null) {
                if (!existing.matchesPayload(tx)) {
                    throw new DuplicateExternalRefConflictException();
                }
                skipped++;
            } else {
                toInsert.add(TransactionPersistenceMapper.toEntity(tx));
            }
        }
        if (!toInsert.isEmpty()) {
            try {
                repository.saveAllAndFlush(toInsert);
            } catch (DataIntegrityViolationException ex) {
                for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                    if (cause instanceof ConstraintViolationException violation
                            && "transactions_external_ref_key".equals(violation.getConstraintName())) {
                        throw new DuplicateExternalRefConflictException();
                    }
                }
                throw ex;
            }
        }
        return new BatchImportResult(transactions.size(), toInsert.size(), skipped);
    }

    @Override
    public Optional<Transaction> findById(TransactionId id) {
        return repository.findById(id.value()).map(TransactionPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByExternalRef(ExternalRef externalRef) {
        return repository.findByExternalRef(externalRef.value()).map(TransactionPersistenceMapper::toDomain);
    }

    @Override
    public PageResult<Transaction> list(ListTransactionsQuery query) {
        Specification<TransactionJpaEntity> spec = (root, ignored, cb) -> cb.conjunction();
        spec = spec.and((root, ignored, cb) -> cb.equal(root.get("accountId"), query.accountId()));
        if (query.from() != null) {
            spec = spec.and((root, ignored, cb) -> cb.greaterThanOrEqualTo(root.get("occurredAt"), query.from()));
        }
        if (query.to() != null) {
            spec = spec.and((root, ignored, cb) -> cb.lessThan(root.get("occurredAt"), query.to()));
        }
        String field = switch (query.sort()) {
            case OCCURRED_AT -> "occurredAt";
            case AMOUNT -> "amount";
            case EXTERNAL_REF -> "externalRef";
            case CATEGORY -> "category";
        };
        Sort.Direction direction = query.descending() ? Sort.Direction.DESC : Sort.Direction.ASC;
        var sort = Sort.by(new Sort.Order(direction, field), new Sort.Order(Sort.Direction.ASC, "id"));
        var page = repository.findAll(spec, PageRequest.of(query.page(), query.size(), sort));
        return new PageResult<>(page.getContent().stream().map(TransactionPersistenceMapper::toDomain).toList(),
                page.getTotalElements(), query.page(), query.size());
    }

    @Override
    public List<CurrencyAggregate> summarizeByCurrency(TransactionSummaryQuery query) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> cq = cb.createTupleQuery();
        Root<TransactionJpaEntity> root = cq.from(TransactionJpaEntity.class);

        List<Predicate> predicates = rangePredicates(cb, root, query.accountId(), query.from(), query.to());
        Expression<BigDecimal> creditSum = cb.sum(cb.<BigDecimal>selectCase()
                .when(cb.equal(root.get("direction"), TransactionDirection.CREDIT), root.get("amount"))
                .otherwise(BigDecimal.ZERO));
        Expression<BigDecimal> debitSum = cb.sum(cb.<BigDecimal>selectCase()
                .when(cb.equal(root.get("direction"), TransactionDirection.DEBIT), root.get("amount"))
                .otherwise(BigDecimal.ZERO));

        cq.multiselect(
                root.get("currency").alias("currency"),
                cb.count(root).alias("cnt"),
                creditSum.alias("credit"),
                debitSum.alias("debit"));
        cq.where(predicates.toArray(Predicate[]::new));
        cq.groupBy(root.get("currency"));
        cq.orderBy(cb.asc(root.get("currency")));

        return entityManager.createQuery(cq).getResultList().stream()
                .map(tuple -> CurrencyAggregate.of(
                        new CurrencyCode(tuple.get("currency", String.class)),
                        tuple.get("cnt", Long.class),
                        tuple.get("credit", BigDecimal.class),
                        tuple.get("debit", BigDecimal.class)))
                .toList();
    }

    private static List<Predicate> rangePredicates(CriteriaBuilder cb, Root<TransactionJpaEntity> root,
                                                   UUID accountId, Instant from, Instant to) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("accountId"), accountId));
        if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("occurredAt"), from));
        }
        if (to != null) {
            predicates.add(cb.lessThan(root.get("occurredAt"), to));
        }
        return predicates;
    }
}
