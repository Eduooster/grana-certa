package com.granacerta.modules.invoice.domain.entity;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialConnection.application.gateway.ExternalInvoice;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.domain.exception.InvalidInvoicePaymentException;
import com.granacerta.modules.invoice.domain.exception.InvalidInvoiceStatusTransitionException;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

public class Invoice {
    private UUID id;

    private UUID accountId;

    private YearMonth referenceMonth;

    private LocalDate closingDate;
    private LocalDate openingDate;

    private LocalDate dueDate;
    private String externalId;

    private BigDecimal totalAmount;



    private InvoiceStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


    public static Invoice create(CreateInvoiceCommand command) {
        if (command == null || command.openingDate() == null || command.closingDate() == null) {
            throw new IllegalArgumentException("Manual invoices require opening and closing dates");
        }

        Invoice invoice = new Invoice();


        invoice.accountId = command.accountId();
        invoice.closingDate = command.closingDate();
        invoice.dueDate = command.dueDate();
        invoice.openingDate = command.openingDate();
        if (invoice.dueDate == null) {
            throw new IllegalArgumentException("Invoice due date is required");
        }
        invoice.referenceMonth = YearMonth.from(invoice.dueDate);

        invoice.status = InvoiceStatus.OPEN;
        invoice.createdAt = LocalDateTime.now();
        invoice.updatedAt = LocalDateTime.now();
        invoice.totalAmount = command.totalAmount();

        invoice.validateCoreData();

        return invoice;
    }

    public static Invoice createFromConnection(
            FinancialAccount account,
            ExternalInvoice externalInvoice
    ) {
        if (account == null || account.getId() == null) {
            throw new IllegalArgumentException("Financial account with an ID is required");
        }
        if (externalInvoice == null || externalInvoice.dueDate() == null) {
            throw new IllegalArgumentException("External invoice due date is required");
        }

        LocalDateTime now = LocalDateTime.now();

        Invoice invoice = new Invoice();


        invoice.setAccountId(account.getId());
        invoice.setReferenceMonth(
                YearMonth.from(externalInvoice.dueDate())
        );
        invoice.setClosingDate(null);
        invoice.setOpeningDate(null);
        invoice.setDueDate(externalInvoice.dueDate().toLocalDate());
        invoice.setExternalId(externalInvoice.externalId());
        invoice.status = InvoiceStatus.OPEN;
        invoice.setCreatedAt(now);
        invoice.setUpdatedAt(now);
        invoice.setTotalAmount(externalInvoice.totalAmount());

        invoice.validateCoreData();

        return invoice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void addPurchaseAmount(BigDecimal amount) {
        if (status != InvoiceStatus.OPEN) {
            throw new IllegalStateException("Only open invoices can receive purchases");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Purchase amount must be greater than zero");
        }
        if (totalAmount == null) {
            throw new IllegalStateException("Invoice total amount is required before adding a purchase");
        }
        totalAmount = totalAmount.add(amount);
        updatedAt = LocalDateTime.now();
    }

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getOpeningDate() {
        return openingDate;
    }

    public void setOpeningDate(LocalDate openingDate) {
        this.openingDate = openingDate;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public YearMonth getReferenceMonth() {
        return referenceMonth;
    }

    public void setReferenceMonth(YearMonth referenceMonth) {
        this.referenceMonth = referenceMonth;
    }

    public LocalDate getClosingDate() {
        return closingDate;
    }

    public void setClosingDate(LocalDate closingDate) {
        this.closingDate = closingDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }



    public InvoiceStatus getStatus() {
        return status;
    }

    public void transitionStatus(InvoiceStatus targetStatus) {
        if (targetStatus == null) {
            throw new IllegalArgumentException("Invoice target status is required");
        }
        if (targetStatus == status) {
            return;
        }
        if (status == null) {
            throw new IllegalStateException("Invoice current status is required");
        }

        boolean allowed = switch (status) {
            case OPEN -> targetStatus == InvoiceStatus.CLOSED;
            case CLOSED -> targetStatus == InvoiceStatus.PAID || targetStatus == InvoiceStatus.OVERDUE;
            case OVERDUE -> targetStatus == InvoiceStatus.PAID;
            case PAID -> false;
        };

        if (!allowed) {
            throw new IllegalStateException("Invalid invoice status transition: " + status + " -> " + targetStatus);
        }
        if (targetStatus == InvoiceStatus.OVERDUE
                && (dueDate == null || !dueDate.isBefore(LocalDate.now()))) {
            throw new IllegalStateException("An invoice can become overdue only after its due date");
        }

        status = targetStatus;
        updatedAt = LocalDateTime.now();
    }

    /** Rebuilds a persisted invoice, preserving its stored lifecycle state. */
    public static Invoice reconstitute(
            UUID id,
            UUID accountId,
            YearMonth referenceMonth,
            LocalDate openingDate,
            LocalDate closingDate,
            LocalDate dueDate,
            BigDecimal totalAmount,
            InvoiceStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String externalId
    ) {
        Invoice invoice = new Invoice();
        invoice.id = id;
        invoice.accountId = accountId;
        invoice.referenceMonth = referenceMonth;
        invoice.openingDate = openingDate;
        invoice.closingDate = closingDate;
        invoice.dueDate = dueDate;
        invoice.totalAmount = totalAmount;
        invoice.status = Objects.requireNonNull(status, "Persisted invoice status is required");
        invoice.createdAt = createdAt;
        invoice.updatedAt = updatedAt;
        invoice.externalId = externalId;
        return invoice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return Objects.equals(id, invoice.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void updateFromExternalData(ExternalInvoice externalInvoice) {
        if (externalInvoice == null || externalInvoice.dueDate() == null) {
            throw new IllegalArgumentException("External invoice due date is required");
        }

        LocalDate updatedDueDate = externalInvoice.dueDate().toLocalDate();
        if (closingDate != null && !updatedDueDate.isAfter(closingDate)) {
            throw new IllegalArgumentException("Invoice due date must be after its closing date");
        }
        this.dueDate = updatedDueDate;

        this.updatedAt = LocalDateTime.now();
    }

    private void validateCoreData() {
        if (accountId == null) {
            throw new IllegalArgumentException("Invoice account ID is required");
        }
        if (referenceMonth == null) {
            throw new IllegalArgumentException("Invoice reference month is required");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("Invoice due date is required");
        }
        if (totalAmount == null) {
            throw new IllegalArgumentException("Invoice total amount is required");
        }
        if ((openingDate == null) != (closingDate == null)) {
            throw new IllegalArgumentException("Invoice opening and closing dates must be provided together");
        }
        if (openingDate != null && openingDate.isAfter(closingDate)) {
            throw new IllegalArgumentException("Invoice opening date must not be after its closing date");
        }
        if (closingDate != null && !dueDate.isAfter(closingDate)) {
            throw new IllegalArgumentException("Invoice due date must be after its closing date");
        }
        if (status == null) {
            throw new IllegalArgumentException("Invoice status is required");
        }
    }

    public void close() {

        if (this.status != InvoiceStatus.OPEN) {
            throw new InvalidInvoiceStatusTransitionException(
                   "Invalid Status transition: " + this.status + " -> " + InvoiceStatus.CLOSED
            );
        }

        this.status = InvoiceStatus.CLOSED;
    }

    public void removePurchaseAmount(BigDecimal amount) {
        if (status != InvoiceStatus.OPEN) {
            throw new IllegalStateException(
                    "Purchases can only be removed from open invoices"
            );
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Purchase amount must be greater than zero"
            );
        }

        if (totalAmount == null || totalAmount.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Invoice total cannot be lower than the purchase amount"
            );
        }

        totalAmount = totalAmount.subtract(amount);
        updatedAt = LocalDateTime.now();
    }

    public void pay(FinancialAccount sourceAccount) {
        Objects.requireNonNull(sourceAccount, "Source account is required");

        if (status != InvoiceStatus.CLOSED
                && status != InvoiceStatus.OVERDUE) {
            throw new InvalidInvoiceStatusTransitionException(
                    "Invoice must be CLOSED or OVERDUE before payment"
            );
        }

        if (totalAmount == null || totalAmount.signum() <= 0) {
            throw new IllegalStateException(
                    "Invoice total amount must be greater than zero"
            );
        }

        if (!sourceAccount.supportsInvoicePayment()) {
            throw new InvalidInvoicePaymentException(
                    "Account type does not support invoice payments"
            );
        }

        sourceAccount.applyDebit(totalAmount);

        status = InvoiceStatus.PAID;
        updatedAt = LocalDateTime.now();
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
}
