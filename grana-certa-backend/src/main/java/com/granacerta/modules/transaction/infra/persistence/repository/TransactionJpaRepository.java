package com.granacerta.modules.transaction.infra.persistence.repository;

import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.infra.persistence.entity.TransactionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {

    Page<TransactionEntity> findAllByUserIdAndActiveTrue(UUID userId, Pageable pageable);



    Optional<TransactionEntity> findByIdAndUserIdAndActiveTrue(UUID transactionId, UUID userId);

    Optional<TransactionEntity> findByExternalId(String externalId);

    Optional<TransactionEntity> findByAccountIdAndExternalId(UUID accountId, String externalId);

    Optional<TransactionEntity> findByAccountIdAndIdempotencyKey(UUID accountId, UUID idempotencyKey);

    boolean existsByAccountIdAndExternalId(UUID accountId, String externalId);



        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
            SELECT t
            FROM TransactionEntity t
            WHERE t.id = :transactionId
              AND t.userId = :userId
              AND t.active = true
            """)
        Optional<TransactionEntity> findByIdAndUserIdAndActiveTrueForUpdate(
                @Param("transactionId") UUID transactionId,
                @Param("userId") UUID userId
        );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT t
    FROM TransactionEntity t
    WHERE t.transferId = :transferId
      AND t.userId = :userId
      AND t.active = true
    ORDER BY t.id ASC
    """)
    List<TransactionEntity> findActiveByTransferIdAndUserIdForUpdate(
            @Param("transferId") UUID transferId,
            @Param("userId") UUID userId
    );


    boolean existsByRecurrenceIdAndRecurrenceOccurrenceDate(
            UUID recurrenceId,
            LocalDate occurrenceDate
    );

    @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM TransactionEntity t
    WHERE t.userId = :userId
      AND t.categoryId = :categoryId
      AND t.type = :type
      AND t.status = :status
      AND t.purpose = :purpose
      AND t.active = true
      AND t.transferId IS NULL
      AND t.transactionDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal sumExpensesByCategoryAndPeriod(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType type,
            TransactionStatus status,
            TransactionPurpose purpose
    );

}
