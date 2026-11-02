package com.granacerta.modules.goal.application.usecase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateGoalCommand(
        UUID userId,
        UUID categoryId,
        BigDecimal limitAmount,
        LocalDate startDate,
        LocalDate endDate
) {}