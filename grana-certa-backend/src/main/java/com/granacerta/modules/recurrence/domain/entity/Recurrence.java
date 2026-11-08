package com.granacerta.modules.recurrence.domain.entity;

import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceCreationMode;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.domain.exception.InvalidRecurrenceConfigurationException;
import com.granacerta.modules.recurrence.domain.exception.InvalidRecurrenceStateException;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

public class Recurrence {
    private final UUID idempotencyKey;
    private final RecurrenceCreationMode creationMode;

    // Nullable metadata permits rehydrating rules created before idempotency was introduced.
    public Recurrence(UUID idempotencyKey, RecurrenceCreationMode creationMode) {
        this.idempotencyKey = idempotencyKey;
        this.creationMode = creationMode;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }

    public RecurrenceCreationMode getCreationMode() {
        return creationMode;
    }

    private UUID id;
    private UUID userId;
    private UUID accountId;
    private UUID categoryId;

    private TransactionType type;
    private BigDecimal amount;

    private LocalDate startDate;
    private LocalDate endDate;

    private RecurrenceFrequency frequency;
    private Integer intervalValue;

    private String description;

    private RecurrenceStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDate nextOccurrence;
    public static Recurrence create(CreateRecurrenceCommand command) {

        Objects.requireNonNull(command, "Command is required");

        Objects.requireNonNull(command.userId(), "User ID is required");
        Objects.requireNonNull(command.idempotencyKey(), "Idempotency key is required");
        Objects.requireNonNull(command.creationMode(), "Creation mode is required");
        Objects.requireNonNull(command.accountId(), "Account ID is required");
        Objects.requireNonNull(command.type(), "Transaction type is required");
        Objects.requireNonNull(command.frequency(), "Frequency is required");
        Objects.requireNonNull(command.startDate(), "Start date is required");

        if (command.amount() == null
                || command.amount().signum() <= 0) {
            throw new InvalidRecurrenceConfigurationException(
                    "Recurrence amount must be greater than zero"
            );
        }

        if (command.interval() == null
                || command.interval() <= 0) {
            throw new InvalidRecurrenceConfigurationException(
                    "Recurrence interval must be greater than zero"
            );
        }

        if (command.endDate() != null
                && command.endDate().isBefore(command.startDate())) {
            throw new InvalidRecurrenceConfigurationException(
                    "End date cannot be before start date"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Recurrence recurrence = new Recurrence(command.idempotencyKey(), command.creationMode());

        recurrence.userId = command.userId();
        recurrence.accountId = command.accountId();
        recurrence.categoryId = command.categoryId();

        recurrence.type = command.type();
        recurrence.amount = command.amount();

        recurrence.startDate = command.startDate();
        recurrence.endDate = command.endDate();

        recurrence.frequency = command.frequency();
        recurrence.intervalValue = command.interval();

        recurrence.description = command.description();

        recurrence.status = RecurrenceStatus.ACTIVE;
        recurrence.nextOccurrence = command.startDate();

        recurrence.createdAt = now;
        recurrence.updatedAt = now;

        return recurrence;
    }

    private LocalDate calculateNextOccurrence() {

        return switch (frequency) {
            case DAILY -> startDate.plusDays(intervalValue);
            case WEEKLY -> startDate.plusWeeks(intervalValue);
            case MONTHLY -> startDate.plusMonths(intervalValue);
            case YEARLY -> startDate.plusYears(intervalValue);
        };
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


    public LocalDate getNextOccurrence() {
        return nextOccurrence;
    }

    public void setNextOccurrence(LocalDate nextOccurrence) {
        this.nextOccurrence = nextOccurrence;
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

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public RecurrenceFrequency getFrequency() {
        return frequency;
    }

    public void setFrequency(RecurrenceFrequency frequency) {
        this.frequency = frequency;
    }

    public Integer getIntervalValue() {
        return intervalValue;
    }

    public void setIntervalValue(Integer intervalValue) {
        this.intervalValue = intervalValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RecurrenceStatus getStatus() {
        return status;
    }

    public void setStatus(RecurrenceStatus status) {
        this.status = status;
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
        Recurrence that = (Recurrence) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public boolean isDueOn(LocalDate date) {
        return status == RecurrenceStatus.ACTIVE
                && nextOccurrence != null
                && !nextOccurrence.isAfter(date);
    }

    public void advanceOccurrence() {
        if (status != RecurrenceStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active recurrences can advance"
            );
        }

        if (nextOccurrence == null) {
            throw new IllegalStateException(
                    "Next occurrence is required"
            );
        }
        LocalDate next = calculateNextOccurrence(nextOccurrence);

        if (!next.isAfter(nextOccurrence)) {
            throw new IllegalStateException(
                    "Next occurrence must be after current occurrence"
            );
        }


        if (endDate != null && next.isAfter(endDate)) {
            this.status = RecurrenceStatus.COMPLETED;
            this.nextOccurrence = null;
        } else {
            this.nextOccurrence = next;
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void completeIfExpired() {
        if (status == RecurrenceStatus.ACTIVE
                && endDate != null
                && nextOccurrence != null
                && nextOccurrence.isAfter(endDate)) {

            this.status = RecurrenceStatus.COMPLETED;
            this.nextOccurrence = null;
            this.updatedAt = LocalDateTime.now();
        }
    }

    private LocalDate calculateNextOccurrence(LocalDate current) {
        return switch (frequency) {
            case DAILY -> current.plusDays(intervalValue);

            case WEEKLY -> current.plusWeeks(intervalValue);

            case MONTHLY -> {
                YearMonth target = YearMonth.from(current)
                        .plusMonths(intervalValue);

                yield target.atDay(
                        Math.min(startDate.getDayOfMonth(),
                                target.lengthOfMonth())
                );
            }

            case YEARLY -> {
                YearMonth target = YearMonth.from(current)
                        .plusYears(intervalValue);

                yield target.atDay(
                        Math.min(startDate.getDayOfMonth(),
                                target.lengthOfMonth())
                );
            }
        };
    }

    public void cancel() {
        if (this.status != RecurrenceStatus.ACTIVE) {
            throw new InvalidRecurrenceStateException("Only active recurrences can be cancelled");
        }

        this.status = RecurrenceStatus.INACTIVE;
        this.nextOccurrence = null;
    }
}
