package com.granacerta.modules.dashboard.web.dto;

import java.util.List;

public record DashboardResponse(
        FinancialSummaryResponse financialSummary,
        List<UpcomingCommitmentResponse> upcomingCommitments,
        MonthlyOverviewResponse monthlyOverview,
        List<HighlightedGoalResponse> highlightedGoals,
        List<RecentTransactionResponse> recentTransactions
) {
}