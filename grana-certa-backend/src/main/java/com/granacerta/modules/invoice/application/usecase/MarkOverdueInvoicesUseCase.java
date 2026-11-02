package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public class MarkOverdueInvoicesUseCase {

    private final InvoiceRepository invoiceRepository;

    public MarkOverdueInvoicesUseCase(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
        public int execute() {
            LocalDate today = LocalDate.now();

            List<Invoice> invoices =
                    invoiceRepository.findClosedDueToBecomeOverdueForUpdate(today);

            for (Invoice invoice : invoices) {
                invoice.transitionStatus(InvoiceStatus.OVERDUE);
            }

            invoiceRepository.saveAll(invoices);

            return invoices.size();
        }
    }
