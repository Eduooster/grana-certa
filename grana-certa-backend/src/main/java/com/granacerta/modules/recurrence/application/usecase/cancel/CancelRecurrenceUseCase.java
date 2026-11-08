package com.granacerta.modules.recurrence.application.usecase.cancel;

import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.exception.RecurrenceNotFoundException;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import org.springframework.transaction.annotation.Transactional;

public class CancelRecurrenceUseCase {

    private final RecurrenceRepository recurrenceRepository;

    public CancelRecurrenceUseCase(RecurrenceRepository recurrenceRepository) {
        this.recurrenceRepository = recurrenceRepository;
    }

    @Transactional
    public void execute(CancelRecurrenceCommand command) {

        Recurrence recurrence = recurrenceRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        command.recurrenceId(),
                        command.userId()
                )
                .orElseThrow(() -> new RecurrenceNotFoundException(
                        "recurrence not found"
                        + command.recurrenceId()
                ));

        recurrence.cancel();

        recurrenceRepository.save(recurrence);
    }
}
