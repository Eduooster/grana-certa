package com.granacerta.modules.recurrence.application.usecase.process;


import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
public class ProcessDueRecurrencesUseCase {

    private static final int BATCH_SIZE = 100;

    private final RecurrenceRepository recurrenceRepository;
    private final ProcessSingleRecurrenceUseCase processSingleRecurrenceUseCase;

    public ProcessDueRecurrencesUseCase(RecurrenceRepository recurrenceRepository, ProcessSingleRecurrenceUseCase processSingleRecurrenceUseCase) {
        this.recurrenceRepository = recurrenceRepository;
        this.processSingleRecurrenceUseCase = processSingleRecurrenceUseCase;
    }

    public ProcessDueRecurrencesResult execute(LocalDate referenceDate) {

        List<UUID> recurrenceIds = recurrenceRepository
                .findDueRecurrenceIds(referenceDate, BATCH_SIZE);

        int processedRecurrences = 0;
        int generatedTransactions = 0;
        int failedRecurrences = 0;

        for (UUID recurrenceId : recurrenceIds) {
            try {
                int generated = processSingleRecurrenceUseCase
                        .execute(recurrenceId, referenceDate);

                generatedTransactions += generated;
                processedRecurrences++;

            } catch (Exception exception) {
                failedRecurrences++;

                log.error(
                        "Failed to process recurrence: {}",
                        recurrenceId,
                        exception
                );
            }
        }

        return new ProcessDueRecurrencesResult(
                processedRecurrences,
                generatedTransactions,
                failedRecurrences
        );
    }
}