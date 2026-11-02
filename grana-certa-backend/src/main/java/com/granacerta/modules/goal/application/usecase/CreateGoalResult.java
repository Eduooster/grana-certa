package com.granacerta.modules.goal.application.usecase;

import com.granacerta.modules.goal.domain.enums.GoalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateGoalResult(
        UUID id,
        UUID categoryId,
        BigDecimal limitAmount,
        LocalDate startDate,
        LocalDate endDate,
        GoalStatus status
) {}
