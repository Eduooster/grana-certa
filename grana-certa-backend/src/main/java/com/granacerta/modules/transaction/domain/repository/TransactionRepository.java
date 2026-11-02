package com.granacerta.modules.transaction.domain.repository;

import com.granacerta.modules.transaction.domain.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {
    Transaction save(Transaction transaction);

    Page<Transaction> findAllByUserIdAndActiveTrue(
            UUID userId,
            Pageable pageable
    );


    Optional<Transaction> findByIdAndUserIdAndActiveTrue(UUID transactionId, UUID userId);

    Optional<Transaction> findByExternalId(String externalId);

    Optional<Transaction> findByAccountIdAndExternalId(UUID accountId, String externalId);

    Optional<Transaction> findByAccountIdAndIdempotencyKey(UUID accountId, UUID idempotencyKey);

    Optional<Transaction> findByIdAndUserIdAndActiveTrueForUpdate(
            UUID transactionId,
            UUID userId
    );



    boolean existsByAccountIdAndExternalId(UUID accountId, String externalId);

    List<Transaction> findActiveByTransferIdAndUserIdForUpdate(
            UUID transferId,
            UUID userId
    );

    boolean existsByRecurrenceIdAndRecurrenceOccurrenceDate(
            UUID recurrenceId,
            LocalDate occurrenceDate
    );


    BigDecimal sumExpensesByCategoryAndPeriod(UUID userId, UUID categoryId, LocalDate startDate, LocalDate endDate);
}
