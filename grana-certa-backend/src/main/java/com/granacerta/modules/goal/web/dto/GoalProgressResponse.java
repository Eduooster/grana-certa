package com.granacerta.modules.goal.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record GoalProgressResponse(
        UUID goalId,
        UUID categoryId,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed
) {}
