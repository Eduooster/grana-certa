package com.granacerta.modules.financialAccount.domain.entity;

import com.granacerta.modules.financialAccount.application.usecase.CreateFinancialAccountCommand;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountSource;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.InsufficientBalanceException;
import com.granacerta.modules.financialAccount.domain.exception.InsufficientCreditLimitException;
import com.granacerta.modules.financialAccount.domain.exception.InconsistentCreditLimitException;
import com.granacerta.modules.financialAccount.domain.exception.InvalidFinancialAccountConfigurationException;
import com.granacerta.modules.financialAccount.domain.exception.UnpostedTransactionBalanceException;
import com.granacerta.modules.financialConnection.domain.entity.FinancialConnection;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class FinancialAccount {
    private UUID id;
    private UUID userId;
    private UUID connectionId;
    private String name;
    private FinancialAccountType
            type;
    private BigDecimal balance;
    private BigDecimal initialBalance;
    private FinancialAccountStatus status;
    private FinancialAccountSource source;
    private String externalId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer closingDay;
    private Integer dueDay;
    private BigDecimal creditLimit;
    private BigDecimal availableCreditLimit;
    public FinancialAccount() { }

    public FinancialAccount(String name, UUID id, UUID userId, UUID connectionId, FinancialAccountType type, BigDecimal balance, BigDecimal initialBalance, FinancialAccountStatus status, FinancialAccountSource source, String externalId, LocalDateTime createdAt, LocalDateTime updatedAt, Integer closingDay, Integer dueDay, BigDecimal creditLimit, BigDecimal availableCreditLimit) {
        this.name = name;
        this.id = id;
        this.userId = userId;
        this.connectionId = connectionId;
        this.type = type;
        this.balance = balance;
        this.initialBalance = initialBalance;
        this.status = status;
        this.source = source;
        this.externalId = externalId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closingDay = closingDay;
        this.dueDay = dueDay;
        this.creditLimit = creditLimit;
        this.availableCreditLimit = availableCreditLimit;
    }

    public static FinancialAccount createDefaultWallet(UUID userId) {
        return new FinancialAccount(
                "Carteira",
                null,
                userId,
                null,
                FinancialAccountType.WALLET,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                FinancialAccountStatus.ACTIVE,
                FinancialAccountSource.MANUAL,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public static FinancialAccount create(CreateFinancialAccountCommand command) {
        FinancialAccount account = new FinancialAccount();

        account.userId = command.userId();
        account.name = command.name();
        account.balance = command.balance();
        account.initialBalance = command.balance();
        account.source   = FinancialAccountSource.MANUAL;
        account.type = command.type();

        account.type = command.type();
        account.status = FinancialAccountStatus.ACTIVE;
        account.createdAt = LocalDateTime.now();
        account.updatedAt = null;

        return account;
    }

    public static FinancialAccount createCreditCardAccount(
            CreateFinancialAccountCommand command
    ) {
        Objects.requireNonNull(command, "Command is required");

        BigDecimal creditLimit = Objects.requireNonNull(
                command.creditLimit(),
                "Credit limit is required"
        );

        if (creditLimit.signum() <= 0) {
            throw new InvalidFinancialAccountConfigurationException(
                    "Credit limit must be greater than zero"
            );
        }

        FinancialAccount account = new FinancialAccount();

        account.userId = command.userId();
        account.name = command.name();

        account.balance = BigDecimal.ZERO;
        account.initialBalance = BigDecimal.ZERO;

        account.source = FinancialAccountSource.MANUAL;
        account.type = FinancialAccountType.CREDIT;
        account.status = FinancialAccountStatus.ACTIVE;

        account.creditLimit = creditLimit;
        account.availableCreditLimit = creditLimit;

        account.closingDay = command.closingDay();
        account.dueDay = command.dueDay();

        account.createdAt = LocalDateTime.now();
        account.updatedAt = null;

        account.validateConfiguredCycleDays();

        return account;
    }

    public static FinancialAccount createFromConnection(FinancialConnection connection, String name, FinancialAccountType type, BigDecimal balance, String externalId) {

        FinancialAccount account = new FinancialAccount();
        account.userId = connection.getUserId();
        account.setConnectionId(connection.getId());
        account.name = name;
        account.balance = balance;
        account.externalId = externalId;
        account.type = type;
        account.status = FinancialAccountStatus.ACTIVE;
        account.initialBalance = balance;
        account.updatedAt = LocalDateTime.now();
        account.source   = FinancialAccountSource.OPEN_FINANCE;

        return account;



    }

    public static FinancialAccount createCreditCardFromConnection(
            FinancialConnection connection,
            String name,
            BigDecimal balance,
            String externalId,
            BigDecimal creditLimit,
            BigDecimal availableCreditLimit,
            Integer dueDay
            ,Integer closeDay
    ) {
        FinancialAccount account = new FinancialAccount();
        account.userId = connection.getUserId();
        account.setConnectionId(connection.getId());
        account.name = name;
        account.balance = balance;
        account.externalId = externalId;
        account.type = FinancialAccountType.CREDIT;
        account.status = FinancialAccountStatus.ACTIVE;
        account.initialBalance = balance;
        account.updatedAt = LocalDateTime.now();
        account.source   = FinancialAccountSource.OPEN_FINANCE;
        account.closingDay = closeDay;
        account.dueDay = dueDay;

        account.creditLimit = creditLimit;
        account.availableCreditLimit = availableCreditLimit;

        account.validateConfiguredCycleDays();

        return account;

    }





    public void applyDebit(BigDecimal amount) {
        ensureCashAccount();
        validatePositiveAmount(amount);

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance for this operation"
            );
        }

        this.balance = this.balance.subtract(amount);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean supportsInvoicePayment() {
        return type == FinancialAccountType.BANK
                || type == FinancialAccountType.WALLET;
    }


    public void applyCredit(BigDecimal amount) {
        ensureCashAccount();
        validatePositiveAmount(amount);

        this.balance = this.balance.add(amount);
        this.updatedAt = LocalDateTime.now();
    }

    private void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }
    }

    public void applyTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction is required");

        if (type == FinancialAccountType.CREDIT) {
            throw new IllegalStateException(
                    "Cannot apply transactions directly to a credit account balance"
            );
        }

        if (transaction.getStatus() != TransactionStatus.POSTED) {
            throw new UnpostedTransactionBalanceException(
                    "Only POSTED transactions can affect account balance"
            );
        }

        if (transaction.getType() == TransactionType.INCOME) {
            applyCredit(transaction.getAmount());
            return;
        }

        if (transaction.getType() == TransactionType.EXPENSE) {
            recordDebit(transaction.getAmount());
            return;
        }

        throw new IllegalArgumentException(
                "Unsupported transaction type: " + transaction.getType()
        );
    }




    public void setClosingDay(Integer closingDay) {
        validateCycleDay(closingDay, "closingDay");
        this.closingDay = closingDay;
    }

    public Integer getDueDay() {
        return dueDay;
    }

    public void setDueDay(Integer dueDay) {
        validateCycleDay(dueDay, "dueDay");
        this.dueDay = dueDay;
    }

    private void validateConfiguredCycleDays() {
        validateCycleDay(closingDay, "closingDay");
        validateCycleDay(dueDay, "dueDay");
    }

    private static void validateCycleDay(Integer day, String fieldName) {
        if (day != null && (day < 1 || day > 31)) {
            throw new InvalidFinancialAccountConfigurationException(fieldName + " must be between 1 and 31");
        }
    }

    public void consumeCreditLimit(BigDecimal amount) {
        validatePositiveAmount(amount);

        if (type != FinancialAccountType.CREDIT) {
            throw new IllegalStateException(
                    "Only credit accounts support credit limit consumption"
            );
        }

        if (availableCreditLimit == null
                || availableCreditLimit.compareTo(amount) < 0) {
            throw availableCreditLimit == null
                    ? new InconsistentCreditLimitException("Available credit limit must be configured")
                    : new InsufficientCreditLimitException("Insufficient available credit limit");
        }

        this.availableCreditLimit =
                this.availableCreditLimit.subtract(amount);

        this.updatedAt = LocalDateTime.now();
    }

    public boolean supportsTransfer() {
        return type == FinancialAccountType.BANK
                || type == FinancialAccountType.WALLET;
    }

    private void ensureCashAccount() {
        if (type == FinancialAccountType.CREDIT) {
            throw new IllegalStateException(
                    "Credit accounts do not support direct balance operations"
            );
        }
    }

    public void recordDebit(BigDecimal amount) {
        ensureCashAccount();
        validatePositiveAmount(amount);

        this.balance = this.balance.subtract(amount);
        this.updatedAt = LocalDateTime.now();
    }

    public void reverseTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction is required");

        if (transaction.getStatus() != TransactionStatus.POSTED) {
            throw new IllegalStateException(
                    "Only posted transactions can be reversed"
            );
        }

        if (!supportsTransfer()) {
            throw new IllegalStateException(
                    "Transaction reversal is not supported for this account type"
            );
        }

        validatePositiveAmount(transaction.getAmount());

        if (transaction.getType() == TransactionType.INCOME) {
            recordDebit(transaction.getAmount());
            return;
        }

        if (transaction.getType() == TransactionType.EXPENSE) {
            applyCredit(transaction.getAmount());
            return;
        }

        throw new IllegalArgumentException(
                "Unsupported transaction type: " + transaction.getType()
        );
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }

    public FinancialAccountStatus getStatus() {
        return status;
    }

    public void setStatus(FinancialAccountStatus status) {
        this.status = status;
    }

    public FinancialAccountType getType() {
        return type;
    }

    public void setType(FinancialAccountType type) {
        this.type = type;
    }

    public FinancialAccountSource getSource() {
        return source;
    }

    public void setSource(FinancialAccountSource source) {
        this.source = source;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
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
        FinancialAccount that = (FinancialAccount) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void restoreCreditLimit(BigDecimal amount) {
        validatePositiveAmount(amount);

        if (type != FinancialAccountType.CREDIT) {
            throw new IllegalStateException(
                    "Only credit accounts support credit limit restoration"
            );
        }

        if (availableCreditLimit == null || creditLimit == null) {
            throw new InconsistentCreditLimitException(
                    "Credit limit values must be configured"
            );
        }

        BigDecimal restoredLimit = availableCreditLimit.add(amount);

        if (restoredLimit.compareTo(creditLimit) > 0) {
            throw new InconsistentCreditLimitException(
                    "Restored credit limit cannot exceed the total credit limit"
            );
        }

        this.availableCreditLimit = restoredLimit;
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public BigDecimal getAvailableCreditLimit() {
        return availableCreditLimit;
    }

    public void setAvailableCreditLimit(BigDecimal availableCreditLimit) {
        this.availableCreditLimit = availableCreditLimit;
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

    public UUID getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(UUID connectionId) {
        this.connectionId = connectionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public Integer getClosingDay() {
        return closingDay;
    }
}
