package com.granacerta.modules.goal.web.dto;

import com.granacerta.modules.goal.domain.enums.GoalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record GoalResponse(
        UUID id,
        UUID categoryId,
        BigDecimal limitAmount,
        LocalDate startDate,
        LocalDate endDate,
        GoalStatus status
) {}