package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface UpcomingCommitmentProjection {

    String getName();

    BigDecimal getAmount();

    LocalDate getDueDate();

    UUID getReferenceId();

    String getType();

    String getCategoryName();
}
