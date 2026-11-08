package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface PendingRecurrenceCommitmentProjection {
    UUID getRecurrenceId();
    LocalDate getRecurrenceOccurrenceDate();
    String getDescription();

    String getCategoryName();
    BigDecimal getAmount();
}
