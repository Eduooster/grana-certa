package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.invoice.domain.exception.InvoiceNotFoundException;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;

import java.util.Objects;
import java.util.UUID;


public class GetInvoiceByIdUseCase {

    private final InvoiceRepository invoiceRepository   ;

    public GetInvoiceByIdUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceDetailsResult execute(UUID invoiceId, UUID userId) {

        Objects.requireNonNull(invoiceId, "Invoice ID is required");
        Objects.requireNonNull(userId, "User ID is required");

        var invoice = invoiceRepository
                .findDetailsByIdAndUserId(invoiceId, userId)
                .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found" + invoiceId));

        var transactions = invoiceRepository
                .findPurchasesByInvoiceIdAndUserId(invoiceId, userId)
                .stream()
                .map(t -> new InvoiceTransactionResult(
                        t.getId(),
                        t.getDescription(),
                        t.getAmount(),
                        t.getTransactionDate(),
                        t.getCategoryId()
                ))
                .toList();

        return new InvoiceDetailsResult(
                invoice.getId(),
                invoice.getAccountId(),
                invoice.getAccountName(),
                invoice.getReferenceMonth(),
                invoice.getStatus(),
                invoice.getOpeningDate(),
                invoice.getClosingDate(),
                invoice.getDueDate(),
                invoice.getTotalAmount(),
                transactions
        );
    }
}
