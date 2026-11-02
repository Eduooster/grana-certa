package com.granacerta.modules.invoice.infra.persistence.repository;

import com.granacerta.modules.invoice.application.usecase.InvoiceSummaryResult;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.infra.persistence.entity.InvoiceEntity;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaInvoiceRepository extends JpaRepository<InvoiceEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invoice from InvoiceEntity invoice where invoice.id = :invoiceId")
    Optional<InvoiceEntity> findByIdForUpdate(@Param("invoiceId") UUID invoiceId);


    Optional<InvoiceEntity> findByAccountIdAndOpeningDateAndClosingDate(
            UUID accountId,
            LocalDate openingDate,
            LocalDate closingDate
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT i
    FROM InvoiceEntity i
    WHERE i.id = :invoiceId
      AND EXISTS (
          SELECT fa.id
          FROM FinancialAccountEntity fa
          WHERE fa.id = i.accountId
            AND fa.userId = :userId
      )
    """)
    Optional<InvoiceEntity> findByIdAndAccountUserIdForUpdate(
            @Param("invoiceId") UUID invoiceId,
            @Param("userId") UUID userId
    );



    Optional<InvoiceEntity> findByExternalIdAndAccountId(String externalId, UUID accountId);

    @Query("""
    SELECT i
    FROM InvoiceEntity i
    JOIN FinancialAccountEntity fa
        ON fa.id = i.accountId
    WHERE i.id = :invoiceId
      AND fa.userId = :userId
    """)
    Optional<InvoiceEntity> findByIdAndAccountUserId(
            @Param("invoiceId") UUID invoiceId,
            @Param("userId") UUID userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT invoice
    FROM InvoiceEntity invoice
    WHERE invoice.status = :status
      AND invoice.closingDate < :date
    ORDER BY invoice.id ASC
    """)
    List<InvoiceEntity> findOpenDueToCloseForUpdate(
            @Param("status") InvoiceStatus status,
            @Param("date") LocalDate date
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT invoice
    FROM InvoiceEntity invoice
    WHERE invoice.status = :status
      AND invoice.dueDate < :date
    ORDER BY invoice.id ASC
    """)
    List<InvoiceEntity> findClosedDueToBecomeOverdueForUpdate(
            @Param("status") InvoiceStatus status,
            @Param("date") LocalDate date
    );

    @Query("""
    SELECT
        i.id AS id,
        a.id AS accountId,
        a.name AS accountName,
        i.referenceMonth AS referenceMonth,
        i.status AS status,
        i.dueDate AS dueDate,
        i.totalAmount AS totalAmount
    FROM InvoiceEntity i
    JOIN FinancialAccountEntity a ON a.id = i.accountId
    WHERE a.userId = :userId
    ORDER BY i.dueDate DESC, i.id DESC
    """)
    List<InvoiceSummaryProjection> findAllSummariesByUserId(
            @Param("userId") UUID userId
    );

    @Query("""
    SELECT
        t.id AS id,
        t.description AS description,
        t.amount AS amount,
        t.transactionDate AS transactionDate,
        t.categoryId AS categoryId
    FROM TransactionEntity t
    WHERE t.invoiceId = :invoiceId
      AND t.userId = :userId
      AND t.active = true
      AND t.purpose = :purpose
      AND t.type = :type
    ORDER BY t.transactionDate DESC, t.createdAt DESC, t.id DESC
    """)
    List<InvoiceTransactionProjection> findPurchasesByInvoiceIdAndUserId(
            @Param("invoiceId") UUID invoiceId,
            @Param("userId") UUID userId,
            @Param("purpose") TransactionPurpose purpose,
            @Param("type") TransactionType type
    );


    @Query("""
    SELECT
        i.id AS id,
        a.id AS accountId,
        a.name AS accountName,
        i.referenceMonth AS referenceMonth,
        i.status AS status,
        i.openingDate AS openingDate,
        i.closingDate AS closingDate,
        i.dueDate AS dueDate,
        i.totalAmount AS totalAmount
    FROM InvoiceEntity i
    JOIN FinancialAccountEntity a ON a.id = i.accountId
    WHERE i.id = :invoiceId
      AND a.userId = :userId
    """)
    Optional<InvoiceDetailsProjection> findDetailsByIdAndUserId(
            @Param("invoiceId") UUID invoiceId,
            @Param("userId") UUID userId
    );

    @Query("""
    SELECT i.accountId
    FROM InvoiceEntity i
    WHERE i.id = :invoiceId
      AND EXISTS (
          SELECT a.id
          FROM FinancialAccountEntity a
          WHERE a.id = i.accountId
            AND a.userId = :userId
      )
    """)
    Optional<UUID> findAccountIdByInvoiceIdAndUserId(
            @Param("invoiceId") UUID invoiceId,
            @Param("userId") UUID userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT invoice
    FROM InvoiceEntity invoice
    WHERE invoice.accountId = :accountId
      AND invoice.openingDate = :openingDate
      AND invoice.closingDate = :closingDate
    """)
    Optional<InvoiceEntity> findByAccountIdAndPeriodForUpdate(
            @Param("accountId") UUID accountId,
            @Param("openingDate") LocalDate openingDate,
            @Param("closingDate") LocalDate closingDate
    );
}
