package com.granacerta.modules.dashboard.infra.adapter;

import com.granacerta.modules.dashboard.application.gateway.DashboardQueryGateway;
import com.granacerta.modules.dashboard.infra.projection.*;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DashboardQueryAdapter implements DashboardQueryGateway {

    private final EntityManager entityManager;

    @Override
    public FinancialAccountSummaryProjection getFinancialAccountSummary(UUID userId) {
        Object[] row = entityManager.createQuery("""
                SELECT COALESCE(SUM(fa.balance), 0), COUNT(fa.id)
                FROM FinancialAccountEntity fa
                WHERE fa.userId = :userId
                  AND fa.status = :status
                  AND fa.type IN :types
                """, Object[].class)
                .setParameter("userId", userId)
                .setParameter("status", FinancialAccountStatus.ACTIVE)
                .setParameter("types", List.of(FinancialAccountType.WALLET, FinancialAccountType.BANK))
                .getSingleResult();
        BigDecimal balance = (BigDecimal) row[0];
        long count = ((Number) row[1]).longValue();
        return new FinancialAccountSummaryProjection() {
            public BigDecimal getTotalBalance() { return balance; }
            public long getConsideredAccountsCount() { return count; }
        };
    }

    @Override
    public InvoiceCommitmentProjection getInvoiceCommitment(UUID userId, LocalDate endDate) {
        BigDecimal amount = getUpcomingCommitments(userId, endDate).stream()
                .map(UpcomingCommitmentProjection::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return () -> amount;
    }

    @Override
    public List<RecurrenceCommitmentProjection> getRecurrenceCommitments(UUID userId) {
        return entityManager.createQuery("""
                SELECT r.id AS id, r.amount AS amount, r.startDate AS startDate,
                       r.endDate AS endDate, r.frequency AS frequency,
                       r.intervalValue AS intervalValue, r.nextOccurrence AS nextOccurrence,
                       r.type AS transactionType, r.description AS description, c.name AS categoryName
                FROM RecurrenceEntity r
                LEFT JOIN CategoryEntity c ON c.id = r.categoryId
                    AND (c.userId = :userId OR c.userId IS NULL)
                WHERE r.userId = :userId AND r.status = :status
                  AND r.type = :type
                """, Tuple.class)
                .setParameter("userId", userId).setParameter("status", RecurrenceStatus.ACTIVE)
                .setParameter("type", TransactionType.EXPENSE)
                .getResultList().stream().<RecurrenceCommitmentProjection>map(t -> new RecurrenceCommitmentProjection() {
                    public UUID getId() { return t.get("id", UUID.class); }
                    public String getDescription() { return t.get("description", String.class); }
                    public String getCategoryName() { return t.get("categoryName", String.class); }
                    public BigDecimal getAmount() { return t.get("amount", BigDecimal.class); }
                    public LocalDate getStartDate() { return t.get("startDate", LocalDate.class); }
                    public LocalDate getEndDate() { return t.get("endDate", LocalDate.class); }
                    public RecurrenceFrequency getFrequency() { return t.get("frequency", RecurrenceFrequency.class); }
                    public Integer getIntervalValue() { return t.get("intervalValue", Integer.class); }
                    public LocalDate getNextOccurrence() { return t.get("nextOccurrence", LocalDate.class); }
                    public TransactionType getTransactionType() { return t.get("transactionType", TransactionType.class); }
                }).toList();
    }

    @Override
    public List<MaterializedRecurrenceOccurrenceProjection> getMaterializedRecurrenceOccurrences(UUID userId, LocalDate endDate) {
        // Any persisted occurrence prevents generation, including inactive/cancelled ones.
        // This is a generation guard, not a claim that every occurrence is an unpaid debt.
        return entityManager.createQuery("""
                SELECT t.recurrenceId AS recurrenceId,
                       t.recurrenceOccurrenceDate AS recurrenceOccurrenceDate
                FROM TransactionEntity t
                WHERE t.userId = :userId AND t.recurrenceId IS NOT NULL
                  AND t.recurrenceOccurrenceDate IS NOT NULL
                  AND t.recurrenceOccurrenceDate <= :endDate
                """, Tuple.class).setParameter("userId", userId).setParameter("endDate", endDate)
                .getResultList().stream()
                .<MaterializedRecurrenceOccurrenceProjection>map(t -> new MaterializedRecurrenceOccurrenceProjection() {
                    public UUID getRecurrenceId() { return t.get("recurrenceId", UUID.class); }
                    public LocalDate getRecurrenceOccurrenceDate() { return t.get("recurrenceOccurrenceDate", LocalDate.class); }
                }).toList();
    }

    @Override
    public List<PendingRecurrenceCommitmentProjection> getPendingRecurrenceCommitments(UUID userId, LocalDate endDate) {
        return entityManager.createQuery("""
                SELECT t.recurrenceId AS recurrenceId,
                       t.recurrenceOccurrenceDate AS recurrenceOccurrenceDate,
                       t.description AS description, t.amount AS amount, c.name AS categoryName
                FROM TransactionEntity t
                LEFT JOIN CategoryEntity c ON c.id = t.categoryId
                    AND (c.userId = :userId OR c.userId IS NULL)
                WHERE t.userId = :userId AND t.active = true
                  AND t.status = :pending AND t.type = :expense
                  AND t.recurrenceId IS NOT NULL AND t.recurrenceOccurrenceDate IS NOT NULL
                  AND t.invoiceId IS NULL AND t.recurrenceOccurrenceDate <= :endDate
                  AND t.transferId IS NULL AND t.purpose <> :invoicePaymentPurpose
                ORDER BY t.recurrenceOccurrenceDate, t.recurrenceId
                """, Tuple.class)
                .setParameter("userId", userId).setParameter("endDate", endDate)
                .setParameter("pending", TransactionStatus.PENDING).setParameter("expense", TransactionType.EXPENSE)
                .setParameter("invoicePaymentPurpose", TransactionPurpose.INVOICE_PAYMENT)
                .getResultList().stream()
                .<PendingRecurrenceCommitmentProjection>map(t -> new PendingRecurrenceCommitmentProjection() {
                    public UUID getRecurrenceId() { return t.get("recurrenceId", UUID.class); }
                    public LocalDate getRecurrenceOccurrenceDate() { return t.get("recurrenceOccurrenceDate", LocalDate.class); }
                    public String getDescription() { return t.get("description", String.class); }
                    public String getCategoryName() { return t.get("categoryName", String.class); }
                    public BigDecimal getAmount() { return t.get("amount", BigDecimal.class); }
                }).toList();
    }

    @Override
    public List<UpcomingCommitmentProjection> getUpcomingCommitments(UUID userId, LocalDate endDate) {
        // Return every eligible invoice: only the final Dashboard list is limited to ten.
        return entityManager.createQuery("""
                SELECT i.id AS id, COALESCE(i.totalAmount, 0) AS amount, i.dueDate AS dueDate
                FROM InvoiceEntity i, FinancialAccountEntity fa
                WHERE i.accountId = fa.id AND fa.userId = :userId
                  AND i.status IN :statuses AND i.dueDate <= :endDate
                ORDER BY i.dueDate, i.id
                """, Tuple.class)
                .setParameter("userId", userId).setParameter("endDate", endDate)
                .setParameter("statuses", List.of(InvoiceStatus.OPEN, InvoiceStatus.CLOSED, InvoiceStatus.OVERDUE))
                .getResultList().stream()
                .<UpcomingCommitmentProjection>map(t -> new UpcomingCommitmentProjection() {
                    public String getName() { return "Fatura"; }
                    public UUID getReferenceId() { return t.get("id", UUID.class); }
                    public String getType() { return "INVOICE"; }
                    public String getCategoryName() { return null; }
                    public BigDecimal getAmount() { return t.get("amount", BigDecimal.class); }
                    public LocalDate getDueDate() { return t.get("dueDate", LocalDate.class); }
                }).toList();
    }

    @Override
    public MonthlyOverviewProjection getMonthlyOverview(UUID userId, LocalDate referenceDate) {
        LocalDate today = referenceDate;
        LocalDate start = today.withDayOfMonth(1);
        LocalDate end = today.withDayOfMonth(today.lengthOfMonth());
        Object[] row = entityManager.createQuery("""
                SELECT COALESCE(SUM(CASE WHEN t.type = :income THEN t.amount ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN t.type = :expense THEN t.amount ELSE 0 END), 0)
                FROM TransactionEntity t
                WHERE t.userId = :userId AND t.active = true AND t.status = :posted
                  AND t.transferId IS NULL AND t.transactionDate BETWEEN :start AND :end
                  AND t.purpose <> :invoicePayment
                """, Object[].class).setParameter("income", TransactionType.INCOME)
                .setParameter("expense", TransactionType.EXPENSE).setParameter("userId", userId)
                .setParameter("invoicePayment", TransactionPurpose.INVOICE_PAYMENT)
                .setParameter("posted", com.granacerta.modules.transaction.domain.enums.TransactionStatus.POSTED)
                .setParameter("start", start).setParameter("end", end).getSingleResult();
        BigDecimal income = (BigDecimal) row[0], expense = (BigDecimal) row[1];
        return new MonthlyOverviewProjection() {
            public BigDecimal getTotalIncome() { return income; }
            public BigDecimal getTotalExpense() { return expense; }
            public BigDecimal getMonthlyResult() { return income.subtract(expense); }
            public String getReferenceMonth() { return YearMonth.from(referenceDate).toString(); }
        };
    }

    @Override
    public List<HighlightedGoalProjection> getHighlightedGoals(UUID userId, LocalDate referenceDate) {
        LocalDate today = referenceDate;
        return entityManager.createQuery("""
                SELECT g.id AS goalId, c.name AS categoryName, g.limitAmount AS targetAmount,
                       COALESCE(SUM(t.amount), 0) AS currentAmount
                FROM GoalEntity g
                LEFT JOIN CategoryEntity c ON c.id = g.categoryId
                    AND (c.userId = :userId OR c.userId IS NULL)
                LEFT JOIN TransactionEntity t ON t.categoryId = g.categoryId
                    AND t.userId = g.userId AND t.active = true AND t.status = :posted AND t.transferId IS NULL
                    AND t.type = :expense AND t.transactionDate BETWEEN g.startDate AND g.endDate
                    AND t.purpose <> :invoicePaymentPurpose
                WHERE g.userId = :userId AND g.startDate <= :today AND g.endDate >= :today
                GROUP BY g.id, c.name, g.limitAmount
                HAVING g.limitAmount > 0
                   AND COALESCE(SUM(t.amount), 0) >= g.limitAmount * 0.8
                """, Tuple.class).setParameter("userId", userId).setParameter("today", today)
                .setParameter("posted", com.granacerta.modules.transaction.domain.enums.TransactionStatus.POSTED)
                .setParameter(
                        "invoicePaymentPurpose",
                        TransactionPurpose.INVOICE_PAYMENT
                )
                .setParameter("expense", TransactionType.EXPENSE).getResultList().stream()

                .<HighlightedGoalProjection>map(t -> {
                    BigDecimal limit = t.get("targetAmount", BigDecimal.class);
                    BigDecimal spent = t.get("currentAmount", BigDecimal.class);
                    return new HighlightedGoalProjection() {
                        public UUID getGoalId() { return t.get("goalId", UUID.class); }
                        public String getGoalName() { return t.get("categoryName", String.class); }
                        public String getCategoryName() { return t.get("categoryName", String.class); }
                        public BigDecimal getTargetAmount() { return limit; }
                        public BigDecimal getCurrentAmount() { return spent; }
                        public BigDecimal getConsumedPercentage() {
                            return limit.signum() == 0 ? BigDecimal.ZERO
                                    : spent.multiply(BigDecimal.valueOf(100))
                                    .divide(limit, 2, java.math.RoundingMode.HALF_UP);
                        }
                    };
                }).toList();
    }

    @Override
    public List<RecentTransactionProjection> getRecentTransactions(UUID userId) {
        return entityManager.createQuery("""
            SELECT t.id AS transactionId,
                   t.description AS name,
                   t.type AS type,
                   t.amount AS amount,
                   t.transactionDate AS transactionDate,
                   c.name AS categoryName
            FROM TransactionEntity t
            LEFT JOIN CategoryEntity c ON c.id = t.categoryId
                AND (c.userId = :userId OR c.userId IS NULL)
            WHERE t.userId = :userId
              AND t.active = true
              AND t.status = :posted
              AND t.transferId IS NULL
              AND t.purpose <> :invoicePaymentPurpose
            ORDER BY t.transactionDate DESC, t.createdAt DESC
            """, Tuple.class)
                .setParameter("userId", userId)
                .setParameter("posted", TransactionStatus.POSTED)
                .setParameter("invoicePaymentPurpose", TransactionPurpose.INVOICE_PAYMENT)
                .setMaxResults(10)
                .getResultList()
                .stream()
                .<RecentTransactionProjection>map(t -> new RecentTransactionProjection() {
                    public LocalDate getTransactionDate() { return t.get("transactionDate", LocalDate.class); }

                    public String getCategoryName() { return t.get("categoryName", String.class); }

                    public UUID getTransactionId() {
                        return t.get("transactionId", UUID.class);
                    }

                    public String getName() {
                        return t.get("name", String.class);
                    }

                    public TransactionType getType() {
                        return t.get("type", TransactionType.class);
                    }

                    public BigDecimal getAmount() {
                        return t.get("amount", BigDecimal.class);
                    }
                })
                .toList();
    }
}
