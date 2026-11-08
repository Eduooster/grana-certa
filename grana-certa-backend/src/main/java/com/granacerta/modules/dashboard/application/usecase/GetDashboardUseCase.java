package com.granacerta.modules.dashboard.application.usecase;

import com.granacerta.modules.dashboard.application.gateway.DashboardQueryGateway;
import com.granacerta.modules.dashboard.infra.projection.*;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class GetDashboardUseCase {

    private final DashboardQueryGateway dashboardQueryGateway;

    public GetDashboardUseCase(DashboardQueryGateway dashboardQueryGateway) {
        this.dashboardQueryGateway = dashboardQueryGateway;
    }

    public DashboardResult execute(UUID userId) {
        LocalDate referenceDate = LocalDate.now();
        LocalDate endDate = referenceDate.plusDays(30);

        FinancialAccountSummaryProjection accountSummary = dashboardQueryGateway.getFinancialAccountSummary(userId);
        List<UpcomingCommitmentProjection> commitments = new ArrayList<>(
                dashboardQueryGateway.getUpcomingCommitments(userId, endDate));

        List<PendingRecurrenceCommitmentProjection> pending =
                dashboardQueryGateway.getPendingRecurrenceCommitments(userId, endDate);
        Set<RecurrenceOccurrenceKey> materializedOccurrences = new HashSet<>();
        dashboardQueryGateway.getMaterializedRecurrenceOccurrences(userId, endDate).forEach(o ->
                materializedOccurrences.add(new RecurrenceOccurrenceKey(o.getRecurrenceId(), o.getRecurrenceOccurrenceDate())));

        Set<RecurrenceOccurrenceKey> includedPending = new HashSet<>();
        for (PendingRecurrenceCommitmentProjection occurrence : pending) {
            RecurrenceOccurrenceKey key = new RecurrenceOccurrenceKey(
                    occurrence.getRecurrenceId(), occurrence.getRecurrenceOccurrenceDate());
            materializedOccurrences.add(key);
            if (includedPending.add(key)) {
                commitments.add(new RecurrenceCommitment(occurrence.getDescription(), occurrence.getAmount(),
                        occurrence.getRecurrenceOccurrenceDate(), occurrence.getRecurrenceId(), occurrence.getCategoryName()));
            }
        }
        addUpcomingRecurrences(commitments, dashboardQueryGateway.getRecurrenceCommitments(userId),
                materializedOccurrences, endDate);

        BigDecimal committed = commitments.stream().map(UpcomingCommitmentProjection::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalBalance = accountSummary.getTotalBalance();
        FinancialSummaryProjection summary = new FinancialSummaryProjection() {
            public BigDecimal getTotalBalance() { return totalBalance; }
            public BigDecimal getCommittedBalance() { return committed; }
            public BigDecimal getEstimatedAvailableBalance() { return totalBalance.subtract(committed); }
            public long getConsideredAccountsCount() { return accountSummary.getConsideredAccountsCount(); }
        };

        MonthlyOverviewProjection monthlyOverview = dashboardQueryGateway.getMonthlyOverview(userId, referenceDate);
        List<HighlightedGoalProjection> goals = dashboardQueryGateway.getHighlightedGoals(userId, referenceDate);
        List<RecentTransactionProjection> recent = dashboardQueryGateway.getRecentTransactions(userId);

        commitments.sort(Comparator.comparing(UpcomingCommitmentProjection::getDueDate)
                .thenComparing(UpcomingCommitmentProjection::getName, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(UpcomingCommitmentProjection::getAmount));
        return new DashboardResult(summary, commitments.stream().limit(10).toList(), monthlyOverview, goals, recent);
    }

    private void addUpcomingRecurrences(List<UpcomingCommitmentProjection> commitments,
                                       List<RecurrenceCommitmentProjection> recurrences,
                                       Set<RecurrenceOccurrenceKey> materializedOccurrences, LocalDate endDate) {
        for (RecurrenceCommitmentProjection recurrence : recurrences) {
            LocalDate date = recurrence.getNextOccurrence();
            if (recurrence.getTransactionType() != TransactionType.EXPENSE || date == null) continue;
            while (!date.isAfter(endDate) && (recurrence.getEndDate() == null || !date.isAfter(recurrence.getEndDate()))) {
                if (!date.isBefore(recurrence.getStartDate())
                        && !materializedOccurrences.contains(new RecurrenceOccurrenceKey(recurrence.getId(), date))) {
                    commitments.add(new RecurrenceCommitment(recurrence.getDescription(), recurrence.getAmount(), date,
                            recurrence.getId(), recurrence.getCategoryName()));
                }
                date = nextOccurrence(recurrence, date);
            }
        }
    }

    private record RecurrenceCommitment(String name, BigDecimal amount, LocalDate dueDate,
                                        UUID referenceId, String categoryName)
            implements UpcomingCommitmentProjection {
        public String getName() { return name; }
        public BigDecimal getAmount() { return amount; }
        public LocalDate getDueDate() { return dueDate; }
        public UUID getReferenceId() { return referenceId; }
        public String getType() { return "RECURRENCE"; }
        public String getCategoryName() { return categoryName; }
    }

    private LocalDate nextOccurrence(RecurrenceCommitmentProjection recurrence, LocalDate current) {
        int interval = recurrence.getIntervalValue() == null || recurrence.getIntervalValue() < 1 ? 1 : recurrence.getIntervalValue();
        return switch (recurrence.getFrequency()) {
            case DAILY -> current.plusDays(interval);
            case WEEKLY -> current.plusWeeks(interval);
            case MONTHLY -> {
                YearMonth next = YearMonth.from(current).plusMonths(interval);
                int day = Math.min(recurrence.getStartDate().getDayOfMonth(), next.lengthOfMonth());
                yield next.atDay(day);
            }
            case YEARLY -> {
                int year = current.getYear() + interval, month = recurrence.getStartDate().getMonthValue();
                yield LocalDate.of(year, month, Math.min(recurrence.getStartDate().getDayOfMonth(), YearMonth.of(year, month).lengthOfMonth()));
            }
        };
    }

    private record RecurrenceOccurrenceKey(UUID recurrenceId, LocalDate occurrenceDate) { }
}
