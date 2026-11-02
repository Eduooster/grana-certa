package com.granacerta.modules.dashboard.web.dto;

import java.math.BigDecimal;

public record FinancialSummaryResponse(
        BigDecimal totalBalance,
        BigDecimal committedBalance,
        BigDecimal estimatedAvailableBalance,
        long consideredAccountsCount
) {
}