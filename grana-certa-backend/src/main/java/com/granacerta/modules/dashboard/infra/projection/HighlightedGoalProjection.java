package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface HighlightedGoalProjection {

    UUID getGoalId();

    String getGoalName();

    String getCategoryName();

    BigDecimal getTargetAmount();

    BigDecimal getCurrentAmount();

    BigDecimal getConsumedPercentage();
}
