package com.granacerta.modules.recurrence.application.usecase.process;

public record ProcessDueRecurrencesResult(
        int processedRecurrences,
        int generatedTransactions,
        int failedRecurrences
) {}