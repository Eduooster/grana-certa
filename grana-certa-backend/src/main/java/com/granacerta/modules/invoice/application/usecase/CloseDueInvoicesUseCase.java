package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public class CloseDueInvoicesUseCase {

    private final InvoiceRepository invoiceRepository;

    public CloseDueInvoicesUseCase(
            InvoiceRepository invoiceRepository
    ) {

        this.invoiceRepository = invoiceRepository;
    }
    @Transactional
        public int execute() {
            LocalDate today = LocalDate.now();

            List<Invoice> invoices =
                    invoiceRepository.findOpenDueToCloseForUpdate(today);

            for (Invoice invoice : invoices) {
                invoice.transitionStatus(InvoiceStatus.CLOSED);
            }

            invoiceRepository.saveAll(invoices);

            return invoices.size();
          }
}