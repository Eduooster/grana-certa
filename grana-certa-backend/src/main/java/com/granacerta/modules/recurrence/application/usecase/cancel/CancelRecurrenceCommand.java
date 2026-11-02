package com.granacerta.modules.recurrence.application.usecase.cancel;

import java.util.UUID;

public record CancelRecurrenceCommand(
        UUID recurrenceId,
        UUID userId
) {
}