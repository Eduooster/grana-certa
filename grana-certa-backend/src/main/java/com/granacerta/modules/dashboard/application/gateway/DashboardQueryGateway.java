package com.granacerta.modules.dashboard.application.gateway;

import com.granacerta.modules.dashboard.infra.projection.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DashboardQueryGateway {

    FinancialAccountSummaryProjection getFinancialAccountSummary(UUID userId);

    InvoiceCommitmentProjection getInvoiceCommitment(UUID userId, LocalDate endDate);

    List<RecurrenceCommitmentProjection> getRecurrenceCommitments(UUID userId);

    List<MaterializedRecurrenceOccurrenceProjection> getMaterializedRecurrenceOccurrences(UUID userId, LocalDate endDate);

    List<PendingRecurrenceCommitmentProjection> getPendingRecurrenceCommitments(UUID userId, LocalDate endDate);

    List<UpcomingCommitmentProjection> getUpcomingCommitments(UUID userId, LocalDate endDate);

    MonthlyOverviewProjection getMonthlyOverview(UUID userId, LocalDate referenceDate);

    List<HighlightedGoalProjection> getHighlightedGoals(UUID userId, LocalDate referenceDate);

    List<RecentTransactionProjection> getRecentTransactions(UUID userId);
}
