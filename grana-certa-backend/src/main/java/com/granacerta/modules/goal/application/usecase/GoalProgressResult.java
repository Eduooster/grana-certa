package com.granacerta.modules.goal.application.usecase;

import java.math.BigDecimal;
import java.util.UUID;

public record GoalProgressResult(
        UUID goalId,
        UUID categoryId,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed
) {}