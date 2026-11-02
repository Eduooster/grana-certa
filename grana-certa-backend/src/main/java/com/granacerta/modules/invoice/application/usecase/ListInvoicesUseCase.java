package com.granacerta.modules.invoice.application.usecase;


import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ListInvoicesUseCase {

    private final InvoiceRepository invoiceRepository;

    public ListInvoicesUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    public List<InvoiceSummaryResult> execute(UUID userId) {

        Objects.requireNonNull(userId, "User ID is required");

        return invoiceRepository.findAllByUserId(userId)
                .stream()
                .map(p -> new InvoiceSummaryResult(
                        p.getId(),
                        p.getAccountId(),
                        p.getAccountName(),
                        p.getReferenceMonth(),
                        p.getStatus(),
                        p.getDueDate(),
                        p.getTotalAmount()
                )).toList();
    }
}