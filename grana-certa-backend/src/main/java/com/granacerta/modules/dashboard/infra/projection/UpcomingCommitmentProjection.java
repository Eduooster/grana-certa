package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface UpcomingCommitmentProjection {

    String getName();

    BigDecimal getAmount();

    LocalDate getDueDate();
}
