package com.granacerta.modules.recurrence.infra.persistence.scheduler;

import com.granacerta.modules.recurrence.application.usecase.process.ProcessDueRecurrencesResult;
import com.granacerta.modules.recurrence.application.usecase.process.ProcessDueRecurrencesUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
@Slf4j
public class RecurrenceScheduler {

    private final ProcessDueRecurrencesUseCase processDueRecurrencesUseCase;

    @Scheduled(cron = "0 0 2 * * *", zone = "America/Sao_Paulo")
    //@Scheduled(cron = "0 * * * * *")
    public void processDueRecurrences() {

        ProcessDueRecurrencesResult result =
                processDueRecurrencesUseCase.execute(
                        LocalDate.now(ZoneId.of("America/Sao_Paulo"))
                );

        log.info(
                "Recurrences processed: {}, transactions generated: {}, failures: {}",
                result.processedRecurrences(),
                result.generatedTransactions(),
                result.failedRecurrences()
        );
    }
}