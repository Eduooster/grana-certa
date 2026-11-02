package com.granacerta.modules.transaction.application.usecase.create;

import com.granacerta.modules.recurrence.RecurrenceData;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionCommand(
        UUID userId,
        UUID accountId,
        UUID categoryId,
        TransactionType type,
        BigDecimal amount,
        LocalDate transactionDate,
        String description,
        UUID recurrenceId,
        LocalDate recurrenceOccurrenceDate,
        TransactionStatus status,
        UUID idempotencyKey

) {
    public CreateTransactionCommand(UUID userId, UUID accountId, UUID categoryId,
                                    TransactionType type, BigDecimal amount,
                                    LocalDate transactionDate, String description,
                                    UUID recurrenceId, LocalDate recurrenceOccurrenceDate,
                                    TransactionStatus status) {
        this(userId, accountId, categoryId, type, amount, transactionDate, description,
                recurrenceId, recurrenceOccurrenceDate, status, null);
    }
}
