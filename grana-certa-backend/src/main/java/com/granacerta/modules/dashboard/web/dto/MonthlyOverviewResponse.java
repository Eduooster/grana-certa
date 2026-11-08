package com.granacerta.modules.dashboard.web.dto;

import java.math.BigDecimal;

public record MonthlyOverviewResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal monthlyResult,
        String referenceMonth
) {
}