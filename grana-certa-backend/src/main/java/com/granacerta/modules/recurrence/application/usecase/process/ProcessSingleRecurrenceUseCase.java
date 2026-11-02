package com.granacerta.modules.recurrence.application.usecase.process;


import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

public class ProcessSingleRecurrenceUseCase {

    private static final int MAX_OCCURRENCES_PER_RUN = 24;

    private final RecurrenceRepository recurrenceRepository;
    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository financialAccountRepository;

    public ProcessSingleRecurrenceUseCase(RecurrenceRepository recurrenceRepository, TransactionRepository transactionRepository, FinancialAccountRepository financialAccountRepository) {
        this.recurrenceRepository = recurrenceRepository;
        this.transactionRepository = transactionRepository;
        this.financialAccountRepository = financialAccountRepository;
    }

    @Transactional
    public int execute(UUID recurrenceId, LocalDate referenceDate) {

        Recurrence recurrence = recurrenceRepository
                .findByIdForUpdate(recurrenceId)
                .orElseThrow(() -> new IllegalStateException(
                        "Recurrence not found"
                ));

        if (recurrence.getStatus() != RecurrenceStatus.ACTIVE) {
            return 0;
        }


        FinancialAccount account = financialAccountRepository
                .findByIdAndUserIdAndActiveTrue(
                        recurrence.getAccountId(),
                        recurrence.getUserId(),
                        FinancialAccountStatus.ACTIVE
                )
                .orElseThrow(() -> new IllegalStateException(
                        "Active financial account not found"
                ));

        if (account.getType() == FinancialAccountType.CREDIT) {
            throw new IllegalStateException(
                    "Credit account recurrences are not supported yet"
            );
        }

        recurrence.completeIfExpired();

        int generated = 0;
        int processed = 0;

        while (recurrence.isDueOn(referenceDate)
                && processed < MAX_OCCURRENCES_PER_RUN) {

            LocalDate occurrenceDate = recurrence.getNextOccurrence();


            boolean exists = transactionRepository
                    .existsByRecurrenceIdAndRecurrenceOccurrenceDate(
                            recurrence.getId(),
                            occurrenceDate
                    );

            if (!exists) {
                Transaction transaction =
                        Transaction.createPendingRecurrenceOccurrence(
                                recurrence,
                                occurrenceDate
                        );

                transactionRepository.save(transaction);
                generated++;
            }

            recurrence.advanceOccurrence();
            processed++;
        }

        recurrenceRepository.save(recurrence);

        return generated;
    }
}