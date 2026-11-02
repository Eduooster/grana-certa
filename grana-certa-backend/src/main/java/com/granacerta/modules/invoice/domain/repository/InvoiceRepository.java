package com.granacerta.modules.invoice.domain.repository;

import com.granacerta.modules.invoice.application.usecase.InvoiceSummaryResult;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceDetailsProjection;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceSummaryProjection;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceTransactionProjection;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository {
    Invoice save(Invoice invoice);

    Optional<Invoice> findByAccountIdAndPeriod(
            UUID accountId,
            LocalDate openingDate,
            LocalDate closingDate
    );

    Optional<Invoice> findByIdForUpdate(UUID invoiceId);

    Optional<Invoice> findByIdAndAccountUserIdForUpdate(
           UUID invoiceId,
             UUID userId
    );

    Optional<UUID> findAccountIdByInvoiceIdAndUserId(
            UUID invoiceId,
            UUID userId
    );



    Optional<Invoice> findByExternalIdAndAccountId(String externalId, UUID accountId);


    Optional<Invoice> findByIdAndAccountUserId(UUID uuid, UUID uuid1);

    Optional<InvoiceDetailsProjection> findDetailsByIdAndUserId(
            UUID invoiceId,
            UUID userId
    );

    List<InvoiceTransactionProjection> findPurchasesByInvoiceIdAndUserId(
            UUID invoiceId,
            UUID userId
    );

    List<Invoice> findOpenDueToCloseForUpdate(LocalDate today);
    void saveAll(List<Invoice> invoices);

    List<Invoice> findClosedDueToBecomeOverdueForUpdate(LocalDate today);

    List<InvoiceSummaryProjection> findAllByUserId(UUID userId);

    Optional<Invoice> findByAccountIdAndPeriodForUpdate(
            UUID accountId,
            LocalDate openingDate,
            LocalDate closingDate
    );


}
