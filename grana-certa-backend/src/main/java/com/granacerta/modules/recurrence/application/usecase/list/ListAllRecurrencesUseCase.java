package com.granacerta.modules.recurrence.application.usecase.list;

import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class ListAllRecurrencesUseCase {


    private final RecurrenceRepository recurrenceRepository;
    public ListAllRecurrencesUseCase(RecurrenceRepository recurrenceRepository) {
        this.recurrenceRepository = recurrenceRepository;
    }

    @Transactional(readOnly = true)
    public List<RecurrenceResult> execute(UUID userId) {

        return recurrenceRepository.findAllByUserId(userId)
                .stream()
                .map(recurrence -> new RecurrenceResult(
                        recurrence.getId(),
                        recurrence.getAccountId(),
                        recurrence.getCategoryId(),
                        recurrence.getType(),
                        recurrence.getAmount(),
                        recurrence.getStartDate(),
                        recurrence.getEndDate(),
                        recurrence.getFrequency(),
                        recurrence.getIntervalValue(),
                        recurrence.getStatus(),
                        recurrence.getNextOccurrence()
                ))
                .toList();
    }
}
