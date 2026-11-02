package com.granacerta.modules.dashboard.infra.projection;

import java.time.LocalDate;
import java.util.UUID;

public interface MaterializedRecurrenceOccurrenceProjection {
    UUID getRecurrenceId();
    LocalDate getRecurrenceOccurrenceDate();
}
