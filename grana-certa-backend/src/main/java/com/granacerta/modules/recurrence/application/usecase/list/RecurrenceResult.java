package com.granacerta.modules.recurrence.application.usecase.list;

import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecurrenceResult(
        UUID id,
        UUID accountId,
        UUID categoryId,
        TransactionType type,
        BigDecimal amount,
        LocalDate startDate,
        LocalDate endDate,
        RecurrenceFrequency frequency,
        Integer intervalValue,
        RecurrenceStatus status,
        LocalDate nextOccurrence
) {
}