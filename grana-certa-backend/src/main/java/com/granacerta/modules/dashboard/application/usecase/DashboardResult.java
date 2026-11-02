package com.granacerta.modules.dashboard.application.usecase;

import com.granacerta.modules.dashboard.infra.projection.*;

import java.util.List;

public record DashboardResult(
        FinancialSummaryProjection financialSummary, List<UpcomingCommitmentProjection> upcomingCommitments, MonthlyOverviewProjection monthlyOverview, List<HighlightedGoalProjection> highlightedGoals, List<RecentTransactionProjection> recentTransactions
) {

}
