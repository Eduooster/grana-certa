package com.granacerta.modules.goal.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateGoalRequest(
        @NotNull UUID categoryId,
        @NotNull @DecimalMin("0.01") BigDecimal limitAmount,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
