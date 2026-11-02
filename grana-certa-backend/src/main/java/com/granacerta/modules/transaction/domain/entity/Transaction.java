package com.granacerta.modules.transaction.domain.entity;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.update.UpdateTransactionCommand;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.exception.InvalidTransactionAmountException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Transaction {
    private UUID id;
    private UUID userId;
    private UUID accountId;
    private UUID categoryId;
    private UUID invoiceId;
    private UUID transferId;
    private UUID recurrenceId;
    private TransactionType type;
    private TransactionPurpose purpose;
    private BigDecimal amount;
    private LocalDate transactionDate;
    private String description;
    private TransactionSource source;
    private String externalId;
    private UUID idempotencyKey;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active = true;
    private TransactionStatus status;
    private LocalDate recurrenceOccurrenceDate;

    public static Transaction createManualTransaction(CreateTransactionCommand command) {

        validatePositiveAmount(command.amount());
        Transaction transaction = new Transaction();

        transaction.userId = command.userId();
        transaction.accountId = command.accountId();
        transaction.categoryId = command.categoryId();
        transaction.type = command.type();
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = command.amount();
        transaction.transactionDate = command.transactionDate();
        transaction.description = command.description();
        transaction.recurrenceId = null;
        transaction.recurrenceOccurrenceDate = null;
        transaction.status = TransactionStatus.POSTED;


        transaction.source = TransactionSource.MANUAL;
        transaction.externalId = null;
        transaction.idempotencyKey = command.idempotencyKey();

        transaction.createdAt = LocalDateTime.now();
        transaction.updatedAt = null;

        transaction.validateRecurrenceData();


        return transaction;
    }

    public static Transaction createInvoicePayment(
            FinancialAccount sourceAccount,
            Invoice invoice,
            LocalDate transactionDate
    ) {
        Objects.requireNonNull(sourceAccount, "Source account is required");
        Objects.requireNonNull(invoice, "Invoice is required");
        Objects.requireNonNull(transactionDate, "Transaction date is required");

        validatePositiveAmount(invoice.getTotalAmount());

        Transaction transaction = new Transaction();


        transaction.userId = sourceAccount.getUserId();
        transaction.accountId = sourceAccount.getId();
        transaction.invoiceId = invoice.getId();

        transaction.type = TransactionType.EXPENSE;
        transaction.purpose = TransactionPurpose.INVOICE_PAYMENT;
        transaction.amount = invoice.getTotalAmount();
        transaction.transactionDate = transactionDate;
        transaction.description = "Pagamento de fatura";
        transaction.source = TransactionSource.MANUAL;
        transaction.status = TransactionStatus.POSTED;

        transaction.active = true;
        transaction.createdAt = LocalDateTime.now();
        transaction.updatedAt = transaction.createdAt;

        return transaction;
    }



    public static Transaction createTransferTransaction(
            UUID userId,
            UUID accountId,
            UUID transferId,
            TransactionType type,
            BigDecimal amount,
            LocalDate transactionDate,
            String description
    ) {
        validatePositiveAmount(amount);
        Transaction transaction = new Transaction();

        transaction.userId = userId;
        transaction.accountId = accountId;
        transaction.transferId = transferId;
        transaction.type = type;
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = amount;
        transaction.transactionDate = transactionDate;
        transaction.description = description;

        transaction.categoryId = null;
        transaction.invoiceId = null;
        transaction.recurrenceId = null;

        transaction.source = TransactionSource.MANUAL;
        transaction.externalId = null;
        transaction.idempotencyKey = null;

        transaction.createdAt = LocalDateTime.now();
        transaction.updatedAt = null;
        transaction.active = true;

        return transaction;
    }



    public static Transaction createInvoiceTransaction(
            UUID userId,
            UUID accountId,
            UUID categoryId,
            TransactionType type,
            BigDecimal amount,
            LocalDate transactionDate,
            String description,
            UUID invoiceId,
            UUID recurrenceId,
            LocalDate recurrenceOccurrenceDate
    ) {
        validatePositiveAmount(amount);

        if (type != TransactionType.EXPENSE) {
            throw new IllegalArgumentException(
                    "Credit card transactions must be expenses"
            );
        }

        if (invoiceId == null) {
            throw new IllegalArgumentException("Invoice is required");
        }

        if ((recurrenceId == null) != (recurrenceOccurrenceDate == null)) {
            throw new IllegalArgumentException(
                    "Recurrence ID and occurrence date must be provided together"
            );
        }

        Transaction transaction = new Transaction();

        transaction.userId = userId;
        transaction.accountId = accountId;
        transaction.categoryId = categoryId;
        transaction.type = type;
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = amount;
        transaction.transactionDate = transactionDate;
        transaction.description = description;

        transaction.source = recurrenceId != null
                ? TransactionSource.RECURRENCE
                : TransactionSource.MANUAL;

        transaction.recurrenceId = recurrenceId;
        transaction.recurrenceOccurrenceDate = recurrenceOccurrenceDate;
        transaction.externalId = null;
        transaction.idempotencyKey = null;
        transaction.invoiceId = invoiceId;

        transaction.createdAt = LocalDateTime.now();
        transaction.updatedAt = null;
        transaction.status = TransactionStatus.POSTED;

        return transaction;
    }
    public static Transaction createRecurrenceTransaction(
            UUID userId,
            UUID accountId,
            UUID categoryId,
            TransactionType type,
            BigDecimal amount,
            LocalDate transactionDate,
            String description,
            UUID recurrenceId,
            LocalDate recurrenceOccurrenceDate
    ) {
        Objects.requireNonNull(userId, "User ID is required");
        Objects.requireNonNull(accountId, "Account ID is required");
        Objects.requireNonNull(type, "Transaction type is required");
        Objects.requireNonNull(transactionDate, "Transaction date is required");
        Transaction transaction = new Transaction();
        transaction.recurrenceId = recurrenceId;
        transaction.recurrenceOccurrenceDate = recurrenceOccurrenceDate;
        transaction.source = TransactionSource.RECURRENCE;
        transaction.validateRecurrenceData();

        validatePositiveAmount(amount);

        if (!transactionDate.equals(recurrenceOccurrenceDate)) {
            throw new IllegalArgumentException(
                    "Transaction date must match recurrence occurrence date"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        transaction.userId = userId;
        transaction.accountId = accountId;
        transaction.categoryId = categoryId;
        transaction.type = type;
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = amount;
        transaction.transactionDate = transactionDate;
        transaction.description = description;

        transaction.status = TransactionStatus.POSTED;

        transaction.externalId = null;
        transaction.idempotencyKey = null;

        transaction.active = true;
        transaction.createdAt = now;
        transaction.updatedAt = now;

        return transaction;
    }

    public static Transaction createFromProvider(
            UUID userId,
            UUID accountId,
            String externalId,
            TransactionType type,
            BigDecimal amount,
            LocalDate transactionDate,
            String description,
            UUID categoryId,UUID billId,TransactionStatus status) {
        validatePositiveAmount(amount);
        Transaction transaction = new Transaction();


        transaction.userId = userId;
        transaction.accountId = accountId;
        transaction.externalId = externalId;
        transaction.idempotencyKey = null;
        transaction.type = type;
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = amount;
        transaction.transactionDate = transactionDate;
        transaction.description = description;
        transaction.source = TransactionSource.OPEN_FINANCE;
        transaction.createdAt = LocalDateTime.now();
        transaction.updatedAt = LocalDateTime.now();
        transaction.active = true;
        transaction.categoryId = categoryId;
        transaction.invoiceId = billId;
        transaction.status = status;

        return transaction;
    }

    public static Transaction createPendingRecurrenceOccurrence(
            Recurrence recurrence,
            LocalDate occurrenceDate
    ) {
        Objects.requireNonNull(recurrence, "Recurrence is required");
        Objects.requireNonNull(occurrenceDate, "Occurrence date is required");

        if (recurrence.getId() == null) {
            throw new IllegalArgumentException(
                    "Recurrence must be persisted before generating transactions"
            );
        }

        if (recurrence.getAmount() == null
                || recurrence.getAmount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Recurrence amount must be greater than zero"
            );
        }

        if (occurrenceDate.isBefore(recurrence.getStartDate())
                || (recurrence.getEndDate() != null
                && occurrenceDate.isAfter(recurrence.getEndDate()))) {
            throw new IllegalArgumentException(
                    "Occurrence date is outside recurrence period"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Transaction transaction = new Transaction();


        transaction.userId = recurrence.getUserId();
        transaction.accountId = recurrence.getAccountId();
        transaction.categoryId = recurrence.getCategoryId();

        transaction.invoiceId = null;
        transaction.transferId = null;

        transaction.recurrenceId = recurrence.getId();
        transaction.recurrenceOccurrenceDate = occurrenceDate;

        transaction.type = recurrence.getType();
        transaction.purpose = TransactionPurpose.STANDARD;
        transaction.amount = recurrence.getAmount();
        transaction.transactionDate = occurrenceDate;
        transaction.description = recurrence.getDescription();

        transaction.source = TransactionSource.RECURRENCE;
        transaction.status = TransactionStatus.PENDING;

        transaction.externalId = null;
        transaction.idempotencyKey = null;

        transaction.active = true;
        transaction.createdAt = now;
        transaction.updatedAt = now;

        return transaction;
    }

    public void validateRecurrenceData() {
        boolean hasRecurrenceId = recurrenceId != null;
        boolean hasOccurrenceDate = recurrenceOccurrenceDate != null;

        if (hasRecurrenceId != hasOccurrenceDate) {
            throw new IllegalArgumentException(
                    "Recurrence ID and occurrence date must be provided together."
            );
        }

        if (source == TransactionSource.RECURRENCE
                && !hasRecurrenceId) {
            throw new IllegalArgumentException(
                    "Recurrence transactions must have recurrence data."
            );
        }

        if (source == TransactionSource.MANUAL
                && hasRecurrenceId) {
            throw new IllegalArgumentException(
                    "Manual transactions cannot have recurrence data."
            );
        }
    }

    private static void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException(
                    "Transaction amount must be greater than zero"
            );
        }
    }




    public void update(UpdateTransactionCommand command) {
        if (command.categoryId() != null) {
            this.categoryId = command.categoryId();
        }

        if (command.description() != null) {
            this.description = command.description();
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void markAsPosted() {
        if (this.status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending transactions can be posted"
            );
        }

        this.status = TransactionStatus.POSTED;
        this.updatedAt = LocalDateTime.now();
    }
    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public  boolean isCreditCardExpense(FinancialAccount account, Transaction transaction) {
        return FinancialAccountType.CREDIT.equals(account.getType())
                && transaction.getType() == TransactionType.EXPENSE;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public LocalDate getRecurrenceOccurrenceDate() {
        return recurrenceOccurrenceDate;
    }

    public void setRecurrenceOccurrenceDate(LocalDate recurrenceOccurrenceDate) {
        this.recurrenceOccurrenceDate = recurrenceOccurrenceDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public UUID getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(UUID invoiceId) {
        this.invoiceId = invoiceId;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public void setTransferId(UUID transferId) {
        this.transferId = transferId;
    }

    public UUID getRecurrenceId() {
        return recurrenceId;
    }

    public void setRecurrenceId(UUID recurrenceId) {
        this.recurrenceId = recurrenceId;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionPurpose getPurpose() { return purpose; }

    public void setPurpose(TransactionPurpose purpose) { this.purpose = purpose; }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TransactionSource getSource() {
        return source;
    }

    public void setSource(TransactionSource source) {
        this.source = source;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(UUID idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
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
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
