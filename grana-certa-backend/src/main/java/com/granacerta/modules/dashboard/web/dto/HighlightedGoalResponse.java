package com.granacerta.modules.dashboard.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record HighlightedGoalResponse(
        UUID goalId,
        String goalName,
        String categoryName,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal consumedPercentage
) {
}