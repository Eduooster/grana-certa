package com.granacerta.modules.invoice.infra.persistence.adapter;

import com.granacerta.modules.invoice.application.usecase.InvoiceSummaryResult;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.infra.persistence.entity.InvoiceEntity;
import com.granacerta.modules.invoice.infra.persistence.mapper.InvoiceEntityMapper;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceDetailsProjection;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceSummaryProjection;
import com.granacerta.modules.invoice.infra.persistence.repository.InvoiceTransactionProjection;
import com.granacerta.modules.invoice.infra.persistence.repository.JpaInvoiceRepository;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class InvoiceRepositoryImpl implements InvoiceRepository {

    private final JpaInvoiceRepository jpaInvoiceRepository;
    private final InvoiceEntityMapper invoiceEntityMapper;



    @Override
    public Invoice save(Invoice invoice) {
        return invoiceEntityMapper.toDomain(jpaInvoiceRepository.save(invoiceEntityMapper.toEntity(invoice)));
    }

    @Override
    public Optional<Invoice> findByAccountIdAndPeriod(UUID accountId, LocalDate openingDate, LocalDate closingDate) {
        return jpaInvoiceRepository.findByAccountIdAndOpeningDateAndClosingDate(
                accountId, openingDate, closingDate
        ).map(invoiceEntityMapper::toDomain);
    }

    @Override
    public Optional<Invoice> findByIdForUpdate(UUID invoiceId) {
        return jpaInvoiceRepository.findByIdForUpdate(invoiceId).map(invoiceEntityMapper::toDomain);
    }

    @Override
    public Optional<Invoice> findByIdAndAccountUserIdForUpdate(UUID invoiceId, UUID userId) {
        return jpaInvoiceRepository.findByIdAndAccountUserIdForUpdate(invoiceId, userId).map(invoiceEntityMapper::toDomain);}

    @Override
    public Optional<UUID> findAccountIdByInvoiceIdAndUserId(
            UUID invoiceId,
            UUID userId
    ) {
        return jpaInvoiceRepository.findAccountIdByInvoiceIdAndUserId(
                invoiceId,
                userId
        );
    }


    @Override
    public Optional<Invoice> findByExternalIdAndAccountId(String externalId, UUID accountId) {
        return jpaInvoiceRepository.findByExternalIdAndAccountId(
                externalId, accountId
        ).map(invoiceEntityMapper::toDomain);
    }

    @Override
    public Optional<Invoice> findByIdAndAccountUserId(UUID id, UUID userId) {
        return jpaInvoiceRepository.findByIdAndAccountUserId(id,userId)
                .map(invoiceEntityMapper::toDomain);
    }

    @Override
    public List<Invoice> findOpenDueToCloseForUpdate(LocalDate date) {
        return jpaInvoiceRepository
                .findOpenDueToCloseForUpdate(InvoiceStatus.OPEN, date)
                .stream()
                .map(invoiceEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Invoice> findClosedDueToBecomeOverdueForUpdate(LocalDate date) {
        return jpaInvoiceRepository
                .findClosedDueToBecomeOverdueForUpdate(InvoiceStatus.CLOSED, date)
                .stream()
                .map(invoiceEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<InvoiceSummaryProjection> findAllByUserId(UUID userId) {
        return jpaInvoiceRepository.findAllSummariesByUserId(userId);
    }

    @Override
    public Optional<Invoice> findByAccountIdAndPeriodForUpdate(
            UUID accountId,
            LocalDate openingDate,
            LocalDate closingDate
    ) {
        return jpaInvoiceRepository
                .findByAccountIdAndPeriodForUpdate(
                        accountId,
                        openingDate,
                        closingDate
                ).map(invoiceEntityMapper::toDomain)    ;
    }

    @Override
    public void saveAll(List<Invoice> invoices) {
        jpaInvoiceRepository.saveAll(invoices.stream().map(invoiceEntityMapper::toEntity).collect(Collectors.toList()));

    }

    @Override
    public Optional<InvoiceDetailsProjection> findDetailsByIdAndUserId(
            UUID invoiceId,
            UUID userId
    ) {
        return jpaInvoiceRepository.findDetailsByIdAndUserId(
                invoiceId,
                userId
        );
    }

    @Override
    public List<InvoiceTransactionProjection> findPurchasesByInvoiceIdAndUserId(
            UUID invoiceId,
            UUID userId
    ) {
        return jpaInvoiceRepository.findPurchasesByInvoiceIdAndUserId(
                invoiceId,
                userId,
                TransactionPurpose.STANDARD,
                TransactionType.EXPENSE
        );
    }


}
