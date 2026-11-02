package com.granacerta.modules.invoice.domain.resolve;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Objects;

public class InvoiceResolver {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceCycleCalculator cycleCalculator;

    public InvoiceResolver(InvoiceRepository invoiceRepository) {
        this(invoiceRepository, new InvoiceCycleCalculator());
    }

    public InvoiceResolver(InvoiceRepository invoiceRepository, InvoiceCycleCalculator cycleCalculator) {
        this.invoiceRepository = invoiceRepository;
        this.cycleCalculator = cycleCalculator;
    }

    public Invoice resolve(
            FinancialAccount account,
            LocalDate transactionDate
    ) {
        Objects.requireNonNull(account, "Financial account is required");
        if (!FinancialAccountType.CREDIT.equals(account.getType())) {
            return null;
        }

        InvoiceCycleCalculator.InvoiceCycle cycle = cycleCalculator.calculate(
                account.getClosingDay(), account.getDueDay(), transactionDate);

        return invoiceRepository
                .findByAccountIdAndPeriod(
                        account.getId(),
                        cycle.openingDate(),
                        cycle.closingDate()
                )
                .orElseGet(() -> invoiceRepository.save(Invoice.create(new CreateInvoiceCommand(
                        account.getUserId(),
                        account.getId(),
                        cycle.openingDate(),
                        cycle.closingDate(),
                        cycle.dueDate(),
                        BigDecimal.ZERO
                ))));
    }
}
