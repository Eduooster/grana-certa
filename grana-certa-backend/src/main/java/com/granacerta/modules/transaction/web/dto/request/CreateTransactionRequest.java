package com.granacerta.modules.transaction.web.dto.request;

import com.granacerta.modules.recurrence.RecurrenceData;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionRequest(
        UUID accountId,

        UUID categoryId,

        @NotNull
        TransactionType type,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotNull
        LocalDate transactionDate,

        @Size(max = 255)
        String description,

        RecurrenceData recurrence,

        /** Reuse this UUID when retrying the same credit card purchase request. */
        UUID idempotencyKey
) {
}
