package com.granacerta.modules.transaction.infra.persistence.adapter;

import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transaction.infra.persistence.mapper.TransactionEntityMapper;
import com.granacerta.modules.transaction.infra.persistence.repository.TransactionJpaRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Slf4j
public class TransactionRepositoryImpl implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    private final TransactionEntityMapper transactionEntityMapper;

    @Override
    public Transaction save(Transaction transaction) {
        var entity = transactionEntityMapper.toEntity(transaction);
        entity.setCreatedAt(entity.getCreatedAt().truncatedTo(ChronoUnit.MICROS));
        log.debug("Persisting transaction externalId={} domainInvoiceId={} entityInvoiceId={}",
                transaction.getExternalId(), transaction.getInvoiceId(), entity.getInvoiceId());

        var savedEntity = jpaRepository.save(entity);
        log.debug("Persisted transaction externalId={} id={} invoiceId={}",
                savedEntity.getExternalId(), savedEntity.getId(), savedEntity.getInvoiceId());
        return transactionEntityMapper.toDomain(savedEntity);
    }

    @Override
    public Page<Transaction> findAllByUserIdAndActiveTrue(UUID userId, Pageable pageable) {
        return jpaRepository
                .findAllByUserIdAndActiveTrue(userId, pageable)
                .map(transactionEntityMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByIdAndUserIdAndActiveTrue(UUID transactionId   , UUID userId) {
        return jpaRepository
                .findByIdAndUserIdAndActiveTrue(transactionId,userId)
                .map(transactionEntityMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByExternalId(String externalId) {
        return jpaRepository
                .findByExternalId(externalId)
                .map(transactionEntityMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByAccountIdAndExternalId(UUID accountId, String externalId) {
        return jpaRepository.findByAccountIdAndExternalId(accountId, externalId)
                .map(transactionEntityMapper::toDomain);
    }

    @Override
    public Optional<Transaction> findByAccountIdAndIdempotencyKey(UUID accountId, UUID idempotencyKey) {
        return jpaRepository.findByAccountIdAndIdempotencyKey(accountId, idempotencyKey)
                .map(transactionEntityMapper::toDomain);
    }


    @Override
    public Optional<Transaction> findByIdAndUserIdAndActiveTrueForUpdate(
            UUID transactionId,
            UUID userId
    ) {
        return jpaRepository
                .findByIdAndUserIdAndActiveTrueForUpdate(
                        transactionId,
                        userId
                ).map(transactionEntityMapper::toDomain);
    }

    @Override
    public boolean existsByAccountIdAndExternalId(UUID accountId, String externalId) {
        return jpaRepository.existsByAccountIdAndExternalId(accountId,externalId);
    }

    @Override
    public List<Transaction> findActiveByTransferIdAndUserIdForUpdate(UUID transferId, UUID userId) {
        return List.of();
    }

    @Override
    public boolean existsByRecurrenceIdAndRecurrenceOccurrenceDate(UUID recurrenceId,
                                                                   LocalDate occurrenceDate) {
        return jpaRepository.existsByRecurrenceIdAndRecurrenceOccurrenceDate(
                recurrenceId,occurrenceDate
        );

    }

    @Override
    public BigDecimal sumExpensesByCategoryAndPeriod(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return jpaRepository.sumExpensesByCategoryAndPeriod(
                userId,
                categoryId,
                startDate,
                endDate,
                TransactionType.EXPENSE,
                TransactionStatus.POSTED,
                TransactionPurpose.STANDARD
        );
    }


}
