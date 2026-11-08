package com.granacerta.modules.recurrence.web.dto;

import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateRecurrenceRequest(
        @NotNull UUID accountId,
        UUID categoryId,
        @NotNull TransactionType type,
        @NotNull BigDecimal amount,
        @NotNull LocalDate startDate,
        @NotNull RecurrenceFrequency frequency,
        @NotNull Integer interval,
        LocalDate endDate,
        String description,
        @NotNull UUID idempotencyKey
) {}
