package com.granacerta;

import com.granacerta.modules.dashboard.application.usecase.DashboardResult;
import com.granacerta.modules.dashboard.application.usecase.GetDashboardUseCase;
import com.granacerta.modules.dashboard.infra.adapter.DashboardQueryAdapter;
import com.granacerta.modules.dashboard.infra.projection.*;
import com.granacerta.modules.financialAccount.domain.enums.*;
import com.granacerta.modules.financialAccount.infra.persistence.entity.FinancialAccountEntity;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.infra.persistence.entity.InvoiceEntity;
import com.granacerta.modules.recurrence.domain.enums.*;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import com.granacerta.modules.transaction.domain.enums.*;
import com.granacerta.modules.transaction.infra.persistence.entity.TransactionEntity;
import com.granacerta.modules.category.domain.enums.*;
import com.granacerta.modules.category.infra.persistence.entity.CategoryEntity;
import com.granacerta.modules.goal.infra.persistence.entity.GoalEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import com.granacerta.modules.recurrence.application.usecase.process.ProcessSingleRecurrenceUseCase;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.recurrence.infra.persistence.adapter.RecurrenceRepostioryImpl;
import com.granacerta.modules.recurrence.infra.persistence.mapper.RecurrenceEntityMapperImpl;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialAccount.infra.persistence.adapter.FinancialAccountImpl;
import com.granacerta.modules.financialAccount.infra.persistence.mapper.FinancialAccountMapperImpl;
import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionUseCase;
import com.granacerta.modules.transaction.application.usecase.confirm.ConfirmPendingTransactionCommand;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transaction.infra.persistence.adapter.TransactionRepositoryImpl;
import com.granacerta.modules.transaction.infra.persistence.mapper.TransactionEntityMapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest
@Import({DashboardQueryAdapter.class, RecurrenceRepostioryImpl.class, RecurrenceEntityMapperImpl.class,
        FinancialAccountImpl.class, FinancialAccountMapperImpl.class,
        TransactionRepositoryImpl.class, TransactionEntityMapperImpl.class})
class DashboardIntegrationTest {

    @Autowired EntityManager em;
    @Autowired DashboardQueryAdapter dashboard;
    @Autowired RecurrenceRepository recurrenceRepository;
    @Autowired TransactionRepository transactionRepository;
    @Autowired FinancialAccountRepository accountRepository;

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 31);
    private MockedStatic<LocalDate> dates;

    @BeforeEach
    void freezeDate() {
        dates = mockStatic(LocalDate.class, CALLS_REAL_METHODS);
        dates.when(LocalDate::now).thenReturn(TODAY);
    }

    @AfterEach
    void restoreDate() {
        dates.close();
    }

    @Test
    void accountSummaryOnlyAddsActiveBankAndWalletAccountsOfUser() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "120.35");
        account(user, FinancialAccountType.WALLET, FinancialAccountStatus.ACTIVE, "9.65");
        account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "500.00");
        account(user, FinancialAccountType.BANK, FinancialAccountStatus.INACTIVE, "800.00");
        account(other, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "900.00");
        em.flush();

        FinancialAccountSummaryProjection result = dashboard.getFinancialAccountSummary(user);
        assertEquals(new BigDecimal("130.00"), result.getTotalBalance());
        assertEquals(2L, result.getConsideredAccountsCount());
    }

    @Test
    void invoiceCommitmentSumsEligibleStatusesForUserIncludingInactiveAccount() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID active = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        UUID inactive = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.INACTIVE, "0");
        UUID foreign = account(other, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        invoice(active, InvoiceStatus.OPEN, "10.00", TODAY);
        invoice(inactive, InvoiceStatus.CLOSED, "20.00", TODAY);
        invoice(active, InvoiceStatus.OVERDUE, "30.00", TODAY.minusDays(2));
        invoice(active, InvoiceStatus.PAID, "400.00", TODAY);
        invoice(foreign, InvoiceStatus.OPEN, "500.00", TODAY);
        em.flush();

        assertEquals(new BigDecimal("60.00"), dashboard.getInvoiceCommitment(user, TODAY.plusDays(30)).getTotalAmount());
    }

    @Test
    void recurrenceQueriesProjectActiveExpenseRulesAndFindBilledOccurrences() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        UUID cat = category(user, "Services");
        LocalDate occurrence = TODAY.withDayOfMonth(1).plusDays(1);
        RecurrenceEntity active = recurrence(user, acc, cat, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "25.50", occurrence);
        recurrence(user, acc, cat, TransactionType.EXPENSE, RecurrenceStatus.INACTIVE, "99", occurrence);
        recurrence(user, acc, cat, TransactionType.INCOME, RecurrenceStatus.ACTIVE, "80", occurrence);
        recurrence(other, acc, cat, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "70", occurrence);
        em.flush();
        UUID invoice = invoice(acc, InvoiceStatus.OPEN, "25.50", occurrence.plusDays(5));
        TransactionEntity tx = transaction(user, acc, cat, invoice, null, active.getId(), TransactionType.EXPENSE,
                TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "25.50", occurrence, "Recurring billed");
        tx.setRecurrenceOccurrenceDate(occurrence);
        em.flush();

        List<RecurrenceCommitmentProjection> rules = dashboard.getRecurrenceCommitments(user);
        assertEquals(1, rules.size());
        assertEquals(active.getId(), rules.get(0).getId());
        assertEquals(new BigDecimal("25.50"), rules.get(0).getAmount());
        assertEquals(occurrence, rules.get(0).getStartDate());
        assertEquals(occurrence, rules.get(0).getNextOccurrence());
        assertEquals(RecurrenceFrequency.MONTHLY, rules.get(0).getFrequency());
        assertEquals(1, rules.get(0).getIntervalValue());
        assertEquals(TransactionType.EXPENSE, rules.get(0).getTransactionType());
        List<MaterializedRecurrenceOccurrenceProjection> billed = dashboard.getMaterializedRecurrenceOccurrences(user, TODAY.plusDays(30));
        assertEquals(1, billed.size());
        assertEquals(active.getId(), billed.get(0).getRecurrenceId());
        assertEquals(occurrence, billed.get(0).getRecurrenceOccurrenceDate());
        assertEquals("Recurring", rules.get(0).getDescription());
    }

    @Test
    void upcomingInvoicesReturnAllEligibleRowsForDashboardConsolidation() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        UUID foreign = account(other, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        LocalDate today = TODAY;
        invoice(acc, InvoiceStatus.OPEN, "1", today.minusDays(1));
        invoice(acc, InvoiceStatus.CLOSED, "2", today);
        invoice(acc, InvoiceStatus.OVERDUE, "3", today.plusDays(30));
        invoice(acc, InvoiceStatus.OPEN, "4", today.plusDays(31));
        invoice(acc, InvoiceStatus.PAID, "5", today.plusDays(2));
        invoice(foreign, InvoiceStatus.OPEN, "6", today.plusDays(2));
        for (int i = 0; i < 11; i++) invoice(acc, InvoiceStatus.OPEN, Integer.toString(10 + i), today.plusDays(2 + i));
        em.flush();

        List<UpcomingCommitmentProjection> result =
                dashboard.getUpcomingCommitments(user, TODAY.plusDays(30));

        assertEquals(14, result.size());


        assertEquals(today.minusDays(1), result.get(0).getDueDate());

        assertEquals("Fatura", result.get(0).getName());


        assertTrue(result.stream()
                .noneMatch(c -> c.getDueDate().isAfter(today.plusDays(30))));


        assertTrue(result.stream()
                .anyMatch(c -> c.getDueDate().isBefore(today)));
    }

    @Test
    void upcomingCommitmentsIncludeOverdueInvoicesWhenUnderLimit() {
        UUID user = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        LocalDate today = TODAY;
        invoice(acc, InvoiceStatus.OPEN, "7.00", today.minusDays(1));
        invoice(acc, InvoiceStatus.CLOSED, "8.00", today.plusDays(5));
        em.flush();

        List<UpcomingCommitmentProjection> result = dashboard.getUpcomingCommitments(user, TODAY.plusDays(30));
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getDueDate().equals(today.plusDays(5))
                && c.getAmount().compareTo(new BigDecimal("8.00")) == 0));
        assertTrue(result.stream().anyMatch(c -> c.getDueDate().equals(today.minusDays(1))
                && c.getAmount().compareTo(new BigDecimal("7.00")) == 0));
    }

    @Test
    void monthlyOverviewFiltersStatusActivityTransfersDatesPurposeAndUser() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        UUID foreign = account(other, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        LocalDate today = TODAY, monthStart = today.withDayOfMonth(1);
        transaction(user, acc, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "100", today, "income");
        transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "30", today, "expense");
        transaction(user, acc, null, null, null, null, TransactionType.INCOME, TransactionStatus.PENDING, TransactionPurpose.STANDARD, true, "200", today, "pending");
        transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, false, "300", today, "inactive");
        TransactionEntity transfer = transaction(user, acc, null, null, UUID.randomUUID(), null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "400", today, "transfer");
        transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.INVOICE_PAYMENT, true, "50", today, "invoice payment");
        transaction(user, acc, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "500", monthStart.minusDays(1), "outside");
        transaction(other, foreign, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "600", today, "foreign");
        em.flush();

        MonthlyOverviewProjection result = dashboard.getMonthlyOverview(user, TODAY);
        assertEquals(new BigDecimal("100.00"), result.getTotalIncome());
        assertEquals(new BigDecimal("30.00"), result.getTotalExpense());
        assertEquals(new BigDecimal("70.00"), result.getMonthlyResult());
    }

    @Test
    void highlightedGoalsUseCurrentPostedExpensesAndEightyPercentThreshold() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        UUID cat = category(user, "Food"), foreignCat = category(other, "Foreign");
        LocalDate today = TODAY;
        goal(user, cat, "100", today.minusDays(10), today.plusDays(10));
        goal(user, foreignCat, "1", today.minusDays(10), today.plusDays(10));
        goal(user, null, "100", today.minusDays(10), today.plusDays(10));
        goal(user, cat, "100", today.minusDays(30), today.minusDays(1));
        goal(user, cat, "0", today.minusDays(10), today.plusDays(10));
        transaction(user, acc, cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "79.99", today, "below");
        transaction(user, acc, cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "0.01", today, "at threshold");
        transaction(user, acc, cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.PENDING, TransactionPurpose.STANDARD, true, "100", today, "pending");
        transaction(other, account(other, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0"), cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "500", today, "foreign user");
        em.flush();

        List<HighlightedGoalProjection> result = dashboard.getHighlightedGoals(user, TODAY);
        assertEquals(1, result.size());
        assertEquals("Food", result.get(0).getCategoryName());
        assertEquals(new BigDecimal("100.00"), result.get(0).getTargetAmount());
        assertEquals(new BigDecimal("80.00"), result.get(0).getCurrentAmount());
        assertEquals(new BigDecimal("80.00"), result.get(0).getConsumedPercentage());
    }

    @Test
    void recentTransactionsFilterAndOrderByDateThenCreatedAtWithTenMaximum() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID acc = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        UUID foreign = account(other, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        LocalDate today = TODAY;
        TransactionEntity invoicePayment = transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.INVOICE_PAYMENT, true, "12", today, "Invoice payment");
        for (int i = 0; i < 11; i++) transaction(user, acc, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, Integer.toString(i + 1), today.minusDays(i + 1), "Recent " + i);
        transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.PENDING, TransactionPurpose.STANDARD, true, "1", today, "pending");
        transaction(user, acc, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, false, "1", today, "inactive");
        transaction(user, acc, null, null, UUID.randomUUID(), null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "1", today, "transfer");
        transaction(other, foreign, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "1", today, "foreign");
        em.flush();

        List<RecentTransactionProjection> result = dashboard.getRecentTransactions(user);
        assertEquals(10, result.size());
        assertTrue(result.stream().noneMatch(r -> r.getTransactionId().equals(invoicePayment.getId())));
        assertEquals("Recent 0", result.get(0).getName());
        assertEquals(TransactionType.INCOME, result.get(0).getType());
        assertEquals(new BigDecimal("1.00"), result.get(0).getAmount());
    }

    @Test
    void dashboardComposesInvoiceAndRecurrenceCommitmentsWithoutDoubleCountingBilledOccurrence() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "1000");
        account(user, FinancialAccountType.WALLET, FinancialAccountStatus.ACTIVE, "200");
        account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "5000");
        UUID cat = category(user, "Housing");
        LocalDate today = TODAY;
        LocalDate occurrence = today.withDayOfMonth(1);
        RecurrenceEntity recurring = recurrence(user, bank, cat, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", occurrence);
        recurring.setEndDate(occurrence);
        recurrence(user, bank, cat, TransactionType.EXPENSE, RecurrenceStatus.INACTIVE, "999", today.plusDays(2));
        UUID billedInvoice = invoice(bank, InvoiceStatus.CLOSED, "100", today.plusDays(5));
        invoice(bank, InvoiceStatus.OVERDUE, "50", today.minusDays(1));
        TransactionEntity billed = transaction(user, bank, cat, billedInvoice, null, recurring.getId(), TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "100", today.minusMonths(1), "Billed occurrence");
        billed.setRecurrenceOccurrenceDate(occurrence);
        transaction(user, bank, cat, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "300", today, "Salary");
        transaction(user, bank, cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "80", today, "Expense");
        transaction(user, bank, cat, null, UUID.randomUUID(), null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "700", today, "Transfer");
        transaction(user, bank, cat, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED, TransactionPurpose.INVOICE_PAYMENT, true, "40", today, "Invoice pay");
        goal(user, cat, "100", today.minusDays(5), today.plusDays(5));
        em.flush();

        DashboardResult result = new GetDashboardUseCase(dashboard).execute(user);
        // Invoice commitments are 100 + 50; the recurrence on day 1 is already billed.
        assertEquals(new BigDecimal("1200.00"), result.financialSummary().getTotalBalance());
        assertEquals(2L, result.financialSummary().getConsideredAccountsCount());
        assertEquals(new BigDecimal("150.00"), result.financialSummary().getCommittedBalance());
        assertEquals(new BigDecimal("1050.00"), result.financialSummary().getEstimatedAvailableBalance());
        assertEquals(new BigDecimal("300.00"), result.monthlyOverview().getTotalIncome());
        assertEquals(new BigDecimal("80.00"), result.monthlyOverview().getTotalExpense());
        assertEquals(new BigDecimal("220.00"), result.monthlyOverview().getMonthlyResult());
        assertTrue(result.upcomingCommitments().stream().noneMatch(c -> c.getName().equals("Recorrência") && c.getDueDate().equals(occurrence)));
        assertTrue(result.upcomingCommitments().stream().anyMatch(c -> c.getDueDate().equals(today.plusDays(5)) && c.getAmount().compareTo(new BigDecimal("100.00")) == 0));
        assertEquals(new BigDecimal("80.00"), result.highlightedGoals().get(0).getCurrentAmount());
    }

    @Test
    void schedulerMaterializationPreservesCommitmentAndConfirmationMovesItToActualBalance() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setDescription("Rent");
        rule.setEndDate(TODAY);
        em.flush();
        assertSummary(user, "3000", "100", "2900");
        assertEquals("Rent", execute(user).upcomingCommitments().getFirst().getName());

        ProcessSingleRecurrenceUseCase scheduler = new ProcessSingleRecurrenceUseCase(
                recurrenceRepository, transactionRepository, accountRepository);
        assertEquals(1, scheduler.execute(rule.getId(), TODAY));
        em.flush(); em.clear();
        assertNull(em.find(RecurrenceEntity.class, rule.getId()).getNextOccurrence());
        assertEquals(RecurrenceStatus.COMPLETED, em.find(RecurrenceEntity.class, rule.getId()).getStatus());
        assertSummary(user, "3000", "100", "2900");
        TransactionEntity pending = em.createQuery("SELECT t FROM TransactionEntity t WHERE t.recurrenceId = :id",
                TransactionEntity.class).setParameter("id", rule.getId()).getSingleResult();
        assertEquals(TransactionStatus.PENDING, pending.getStatus());
        assertEquals("Rent", execute(user).upcomingCommitments().getFirst().getName());

        new ConfirmPendingTransactionUseCase(transactionRepository, accountRepository)
                .execute(new ConfirmPendingTransactionCommand(pending.getId(), user));
        em.flush(); em.clear();
        assertSummary(user, "2900", "0", "2900");
        assertEquals(TransactionStatus.POSTED, em.find(TransactionEntity.class, pending.getId()).getStatus());
        assertEquals(money("100"), execute(user).monthlyOverview().getTotalExpense());
    }

    @Test
    void schedulerAdvancingPastTwoPendingOccurrencesDoesNotHideEitherAndPostingRemovesOnlyOne() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY.minusDays(1));
        rule.setFrequency(RecurrenceFrequency.DAILY);
        rule.setEndDate(TODAY);
        em.flush();
        assertSummary(user, "3000", "200", "2800");
        assertEquals(2, new ProcessSingleRecurrenceUseCase(recurrenceRepository, transactionRepository, accountRepository)
                .execute(rule.getId(), TODAY));
        em.flush(); em.clear();
        assertSummary(user, "3000", "200", "2800");
        assertEquals(2, dashboard.getPendingRecurrenceCommitments(user, TODAY.plusDays(30)).size());
        TransactionEntity pending = em.createQuery("SELECT t FROM TransactionEntity t WHERE t.recurrenceId = :id ORDER BY t.recurrenceOccurrenceDate",
                TransactionEntity.class).setParameter("id", rule.getId()).getResultList().getFirst();
        new ConfirmPendingTransactionUseCase(transactionRepository, accountRepository)
                .execute(new ConfirmPendingTransactionCommand(pending.getId(), user));
        em.flush(); em.clear();
        assertSummary(user, "2900", "100", "2800");
        assertEquals(1, dashboard.getPendingRecurrenceCommitments(user, TODAY.plusDays(30)).size());
    }

    @Test
    void completedAndInactiveRecurrencesKeepPendingDebtsIncludingOverdueOnes() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity completed = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.COMPLETED, "100", TODAY.minusDays(5));
        completed.setEndDate(TODAY.minusDays(5));
        occurrence(completed, TODAY.minusDays(5), TransactionStatus.PENDING, true, null, "Final installment");
        RecurrenceEntity inactive = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.INACTIVE, "100", TODAY.plusDays(3));
        occurrence(inactive, TODAY.plusDays(3), TransactionStatus.PENDING, true, null, "Inactive rule debt");
        assertSummary(user, "3000", "200", "2800");
        assertEquals("Final installment", execute(user).upcomingCommitments().getFirst().getName());
        assertEquals(TODAY.minusDays(5), execute(user).upcomingCommitments().getFirst().getDueDate());
    }

    @Test
    void pendingQueryFiltersIncomeInactiveMissingOccurrenceInvoiceAndForeignUser() {
        UUID user = UUID.randomUUID(), other = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity expense = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.COMPLETED, "100", TODAY);
        occurrence(expense, TODAY.minusDays(1), TransactionStatus.PENDING, true, null, "Overdue");
        occurrence(expense, TODAY.plusDays(30), TransactionStatus.PENDING, true, null, "Boundary");
        occurrence(expense, TODAY.plusDays(31), TransactionStatus.PENDING, true, null, "Outside");
        occurrence(expense, TODAY.plusDays(1), TransactionStatus.PENDING, false, null, "Cancelled");
        occurrence(expense, TODAY.plusDays(2), TransactionStatus.POSTED, true, null, "Posted");
        UUID invoice = invoice(bank, InvoiceStatus.PAID, "100", TODAY);
        occurrence(expense, TODAY.plusDays(3), TransactionStatus.PENDING, true, invoice, "Billed");
        transaction(user, bank, null, null, null, expense.getId(), TransactionType.EXPENSE,
                TransactionStatus.PENDING, TransactionPurpose.STANDARD, true, "100", TODAY, "No occurrence date");
        transaction(user, bank, null, null, null, null, TransactionType.EXPENSE,
                TransactionStatus.PENDING, TransactionPurpose.STANDARD, true, "100", TODAY, "Not recurring");
        TransactionEntity payment = occurrence(expense, TODAY.plusDays(4), TransactionStatus.PENDING, true, null, "Payment");
        payment.setPurpose(TransactionPurpose.INVOICE_PAYMENT);
        TransactionEntity transfer = occurrence(expense, TODAY.plusDays(5), TransactionStatus.PENDING, true, null, "Transfer");
        transfer.setTransferId(UUID.randomUUID());
        RecurrenceEntity income = recurrence(user, bank, null, TransactionType.INCOME,
                RecurrenceStatus.ACTIVE, "500", TODAY);
        occurrence(income, TODAY, TransactionStatus.PENDING, true, null, "Income");
        RecurrenceEntity foreign = recurrence(other, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "1000", TODAY);
        occurrence(foreign, TODAY, TransactionStatus.PENDING, true, null, "Foreign");
        em.flush();
        List<PendingRecurrenceCommitmentProjection> pending = dashboard.getPendingRecurrenceCommitments(user, TODAY.plusDays(30));
        assertEquals(2, pending.size());
        assertEquals("Overdue", pending.getFirst().getDescription());
        assertEquals(TODAY.plusDays(30), pending.getLast().getRecurrenceOccurrenceDate());
        assertSummary(user, "3000", "200", "2800");
    }

    @ParameterizedTest
    @ValueSource(strings = {"OPEN", "CLOSED", "OVERDUE", "PAID"})
    void billedOccurrenceUsesInvoiceStatusAndHorizonInsteadOfBeingReprojected(String status) {
        UUID user = UUID.randomUUID();
        UUID card = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.INACTIVE, "0");
        RecurrenceEntity rule = recurrence(user, card, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        UUID invoice = invoice(card, InvoiceStatus.valueOf(status), "100", TODAY.plusDays(30));
        occurrence(rule, TODAY, TransactionStatus.POSTED, true, invoice, "Billed");
        boolean paid = status.equals("PAID");
        assertSummary(user, "0", paid ? "0" : "100", paid ? "0" : "-100");
        assertEquals(paid ? 0 : 1, execute(user).upcomingCommitments().size());
        em.find(InvoiceEntity.class, invoice).setDueDate(TODAY.plusDays(31));
        em.flush();
        assertSummary(user, "0", "0", "0");
        assertTrue(execute(user).upcomingCommitments().isEmpty());
    }

    @Test
    void cancelledOccurrencesAreNotRegeneratedEvenWhenNextOccurrenceStillPointsAtThem() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        occurrence(rule, TODAY, TransactionStatus.PENDING, false, null, "Cancelled");
        assertSummary(user, "3000", "0", "3000");
        assertTrue(execute(user).upcomingCommitments().isEmpty());
    }

    @Test
    void postedOccurrenceIsNotReprojectedEvenWithStaleGenerationCursor() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "2900");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        occurrence(rule, TODAY, TransactionStatus.POSTED, true, null, "Already posted");
        assertSummary(user, "2900", "0", "2900");
    }

    @Test
    void orphanInvoiceReferenceDoesNotRecreateAnOccurrenceFromTheRule() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        occurrence(rule, TODAY, TransactionStatus.POSTED, true, UUID.randomUUID(), "Orphan import");
        // Invoice references have no FK. Do not infer an unpaid amount from corrupt linkage.
        assertSummary(user, "3000", "0", "3000");
    }

    @Test
    void futureRulesRespectInclusiveHorizonEndDateAndDoNotAddIncome() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", TODAY.plusDays(30));
        recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "999", TODAY.plusDays(31));
        recurrence(user, bank, null, TransactionType.INCOME, RecurrenceStatus.ACTIVE, "999", TODAY.plusDays(1));
        RecurrenceEntity daily = recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "10", TODAY.plusDays(1));
        daily.setFrequency(RecurrenceFrequency.DAILY); daily.setEndDate(TODAY.plusDays(3));
        assertSummary(user, "3000", "130", "2870");
        assertEquals(4, execute(user).upcomingCommitments().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {29, 30, 31})
    void monthlyRulesClampInFebruaryAndRestoreOriginalDayInMarch(int day) {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        LocalDate january = LocalDate.of(2027, 1, day);
        setReferenceDate(LocalDate.of(2027, 1, 31));
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", january);
        rule.setEndDate(LocalDate.of(2027, 3, 31));
        DashboardResult first = execute(user);
        assertEquals(money("200"), first.financialSummary().getCommittedBalance());
        assertEquals(List.of(january, LocalDate.of(2027, 2, 28)),
                first.upcomingCommitments().stream().map(UpcomingCommitmentProjection::getDueDate).toList());
        setReferenceDate(LocalDate.of(2027, 3, 1));
        DashboardResult march = execute(user);
        assertEquals(money("300"), march.financialSummary().getCommittedBalance());
        assertEquals(LocalDate.of(2027, 3, day), march.upcomingCommitments().getLast().getDueDate());
    }

    @Test
    void consolidationUsesAllAmountsAndMonthlyOverviewStaysInCalendarMonth() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        UUID card = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        invoice(card, InvoiceStatus.CLOSED, "800", TODAY.plusDays(15));
        recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", TODAY.plusDays(1));
        recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "200", TODAY.plusDays(30));
        transaction(user, bank, null, null, null, null, TransactionType.INCOME, TransactionStatus.POSTED,
                TransactionPurpose.STANDARD, true, "500", TODAY, "October income");
        transaction(user, bank, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED,
                TransactionPurpose.STANDARD, true, "50", TODAY, "October expense");
        transaction(user, bank, null, null, null, null, TransactionType.EXPENSE, TransactionStatus.POSTED,
                TransactionPurpose.STANDARD, true, "900", TODAY.plusDays(1), "November expense");
        assertSummary(user, "3000", "1100", "1900");
        DashboardResult result = execute(user);
        assertEquals(money("500"), result.monthlyOverview().getTotalIncome());
        assertEquals(money("50"), result.monthlyOverview().getTotalExpense());
        assertEquals(money("450"), result.monthlyOverview().getMonthlyResult());
        assertEquals(3, result.upcomingCommitments().size());
    }

    @Test
    void moreThanTenMixedCommitmentsAreAllSummedAndListHasDeterministicOrder() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "3000");
        invoice(bank, InvoiceStatus.OPEN, "100", TODAY);
        RecurrenceEntity pending = recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.COMPLETED, "100", TODAY);
        occurrence(pending, TODAY, TransactionStatus.PENDING, true, null, "A pending");
        RecurrenceEntity rule = recurrence(user, bank, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setFrequency(RecurrenceFrequency.DAILY); rule.setEndDate(TODAY.plusDays(10));
        rule.setDescription("Z future");
        assertSummary(user, "3000", "1300", "1700");
        DashboardResult result = execute(user);
        assertEquals(10, result.upcomingCommitments().size());
        assertEquals(List.of("A pending", "Fatura", "Z future"), result.upcomingCommitments().subList(0, 3)
                .stream().map(UpcomingCommitmentProjection::getName).toList());
        assertEquals(result.upcomingCommitments().stream().map(UpcomingCommitmentProjection::getDueDate).toList(),
                execute(user).upcomingCommitments().stream().map(UpcomingCommitmentProjection::getDueDate).toList());
    }

    @Test
    void pendingBilledOccurrenceIsCountedOnlyByItsEligibleInvoice() {
        UUID user = UUID.randomUUID();
        UUID card = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        RecurrenceEntity rule = recurrence(user, card, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        UUID billed = invoice(card, InvoiceStatus.OPEN, "100", TODAY.plusDays(5));
        occurrence(rule, TODAY, TransactionStatus.PENDING, true, billed, "Billed pending");
        assertSummary(user, "0", "100", "-100");
        assertEquals(1, execute(user).upcomingCommitments().size());
        assertEquals("Fatura", execute(user).upcomingCommitments().getFirst().getName());
    }

    @Test
    void cancelledBilledOccurrenceIsNotProjectedAfterInvoiceAmountIsReversed() {
        UUID user = UUID.randomUUID();
        UUID card = account(user, FinancialAccountType.CREDIT, FinancialAccountStatus.ACTIVE, "0");
        RecurrenceEntity rule = recurrence(user, card, null, TransactionType.EXPENSE, RecurrenceStatus.ACTIVE, "100", TODAY);
        rule.setEndDate(TODAY);
        UUID billed = invoice(card, InvoiceStatus.OPEN, "0", TODAY.plusDays(5));
        occurrence(rule, TODAY, TransactionStatus.POSTED, false, billed, "Cancelled purchase");
        assertSummary(user, "0", "0", "0");
        assertTrue(execute(user).upcomingCommitments().stream().allMatch(c -> c.getName().equals("Fatura")));
    }

    @Test
    void dashboardResponseCarriesCommitmentOriginsCategoriesAndReferenceMonth() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "1000");
        UUID ruleCategory = category(user, "Services"), occurrenceCategory = category(user, "Housing");
        UUID invoiceId = invoice(bank, InvoiceStatus.OPEN, "50", TODAY);
        RecurrenceEntity future = recurrence(user, bank, ruleCategory, TransactionType.EXPENSE,
                RecurrenceStatus.ACTIVE, "100", TODAY.plusDays(1));
        future.setEndDate(TODAY.plusDays(1));
        future.setDescription("Fatura");
        RecurrenceEntity completed = recurrence(user, bank, ruleCategory, TransactionType.EXPENSE,
                RecurrenceStatus.COMPLETED, "200", TODAY.plusDays(2));
        TransactionEntity pending = occurrence(completed, TODAY.plusDays(2), TransactionStatus.PENDING,
                true, null, "Pending rent");
        pending.setCategoryId(occurrenceCategory);

        var response = org.mapstruct.factory.Mappers.getMapper(
                com.granacerta.modules.dashboard.web.mapper.DashboardWebMapper.class).toResponse(execute(user));
        assertEquals(3, response.upcomingCommitments().size());
        var invoice = response.upcomingCommitments().get(0);
        assertEquals(invoiceId, invoice.referenceId());
        assertEquals("INVOICE", invoice.type());
        assertNull(invoice.categoryName());
        var projected = response.upcomingCommitments().get(1);
        assertEquals(future.getId(), projected.referenceId());
        assertEquals("RECURRENCE", projected.type());
        assertEquals("Services", projected.categoryName());
        var materialized = response.upcomingCommitments().get(2);
        assertEquals(completed.getId(), materialized.referenceId());
        assertEquals("RECURRENCE", materialized.type());
        assertEquals("Housing", materialized.categoryName());
        assertEquals("2026-10", response.monthlyOverview().referenceMonth());
        assertEquals(money("350"), response.financialSummary().committedBalance());
        assertEquals("2027-02", dashboard.getMonthlyOverview(user, LocalDate.of(2027, 2, 15)).getReferenceMonth());
    }

    @Test
    void recentTransactionResponsePreservesRowsWithOptionalOrUnavailableCategories() {
        UUID user = UUID.randomUUID();
        UUID bank = account(user, FinancialAccountType.BANK, FinancialAccountStatus.ACTIVE, "0");
        UUID own = category(user, "Food"), system = category(null, "System");
        UUID foreign = category(UUID.randomUUID(), "Private category");
        UUID[] categories = {own, system, null, UUID.randomUUID(), foreign};
        String[] names = {"Food", "System", null, null, null};
        UUID[] ids = new UUID[categories.length];
        for (int i = 0; i < categories.length; i++) {
            ids[i] = transaction(user, bank, categories[i], null, null, null, TransactionType.EXPENSE,
                    TransactionStatus.POSTED, TransactionPurpose.STANDARD, true, "10", TODAY.minusDays(i), "Purchase").getId();
        }
        var response = org.mapstruct.factory.Mappers.getMapper(
                com.granacerta.modules.dashboard.web.mapper.DashboardWebMapper.class).toResponse(execute(user));
        assertEquals(categories.length, response.recentTransactions().size());
        for (int i = 0; i < categories.length; i++) {
            var recent = response.recentTransactions().get(i);
            assertEquals(ids[i], recent.transactionId());
            assertEquals(TODAY.minusDays(i), recent.transactionDate());
            assertEquals(names[i], recent.categoryName());
        }
    }

    @Test
    void dashboardCapturesReferenceDateOnlyOnce() {
        dates.clearInvocations();
        execute(UUID.randomUUID());
        dates.verify(LocalDate::now, times(1));
    }

    private TransactionEntity occurrence(RecurrenceEntity rule, LocalDate date, TransactionStatus status,
                                         boolean active, UUID invoice, String description) {
        TransactionEntity tx = transaction(rule.getUserId(), rule.getAccountId(), rule.getCategoryId(), invoice,
                null, rule.getId(), rule.getType(), status, TransactionPurpose.STANDARD, active,
                rule.getAmount().toPlainString(), date, description);
        tx.setRecurrenceOccurrenceDate(date); tx.setSource(TransactionSource.RECURRENCE); em.flush();
        return tx;
    }

    private void setReferenceDate(LocalDate referenceDate) {
        dates.when(LocalDate::now).thenReturn(referenceDate);
    }

    private DashboardResult execute(UUID user) {
        em.flush();
        return new GetDashboardUseCase(dashboard).execute(user);
    }

    private void assertSummary(UUID user, String actual, String committed, String available) {
        DashboardResult result = execute(user);
        assertEquals(0, money(actual).compareTo(result.financialSummary().getTotalBalance()), "totalBalance");
        assertEquals(0, money(committed).compareTo(result.financialSummary().getCommittedBalance()), "committedBalance");
        assertEquals(0, money(available).compareTo(result.financialSummary().getEstimatedAvailableBalance()), "estimatedAvailableBalance");
    }

    private UUID account(UUID user, FinancialAccountType type, FinancialAccountStatus status, String balance) {
        FinancialAccountEntity a = new FinancialAccountEntity();
        a.setUserId(user); a.setName(type.name()); a.setType(type); a.setBalance(money(balance));
        a.setInitialBalance(BigDecimal.ZERO); a.setStatus(status); a.setSource(FinancialAccountSource.MANUAL);
        em.persist(a); em.flush(); return a.getId();
    }

    private UUID invoice(UUID account, InvoiceStatus status, String amount, LocalDate due) {
        InvoiceEntity i = new InvoiceEntity(); i.setAccountId(account); i.setReferenceMonth(YearMonth.from(due));
        // Imported/manual dashboard fixtures do not need a billing cycle. Null periods
        // also let one account have several invoices without violating cycle uniqueness.
        i.setDueDate(due); i.setOpeningDate(null); i.setClosingDate(null);
        i.setTotalAmount(money(amount)); i.setStatus(status); em.persist(i); em.flush(); return i.getId();
    }

    private RecurrenceEntity recurrence(UUID user, UUID account, UUID category, TransactionType type,
                                         RecurrenceStatus status, String amount, LocalDate next) {
        RecurrenceEntity r = new RecurrenceEntity(); r.setUserId(user); r.setAccountId(account); r.setCategoryId(category);
        r.setType(type); r.setAmount(money(amount)); r.setDescription("Recurring"); r.setFrequency(RecurrenceFrequency.MONTHLY);
        r.setStatus(status); r.setIntervalValue(1); r.setStartDate(next); r.setNextOccurrence(next); em.persist(r); em.flush(); return r;
    }

    private TransactionEntity transaction(UUID user, UUID account, UUID category, UUID invoice, UUID transfer,
                                           UUID recurrence, TransactionType type, TransactionStatus status,
                                           TransactionPurpose purpose, boolean active, String amount, LocalDate date, String description) {
        TransactionEntity t = new TransactionEntity(); t.setUserId(user); t.setAccountId(account); t.setCategoryId(category);
        t.setInvoiceId(invoice); t.setTransferId(transfer); t.setRecurrenceId(recurrence); t.setType(type); t.setPurpose(purpose);
        t.setAmount(money(amount)); t.setTransactionDate(date); t.setDescription(description); t.setSource(TransactionSource.MANUAL);
        t.setActive(active); t.setStatus(status); t.setCreatedAt(date.atStartOfDay()); em.persist(t); em.flush(); return t;
    }

    private UUID category(UUID user, String name) {
        CategoryEntity c = new CategoryEntity(); c.setUserId(user); c.setName(name); c.setType(CategoryType.EXPENSE);
        c.setStatus(CategoryStatus.ACTIVE); c.setCode(name.toUpperCase()); c.setCategorySource(CategorySource.MANUAL);
        em.persist(c); em.flush(); return c.getId();
    }

    private void goal(UUID user, UUID category, String limit, LocalDate start, LocalDate end) {
        GoalEntity g = new GoalEntity(); g.setUserId(user); g.setCategoryId(category); g.setLimitAmount(money(limit));
        g.setStartDate(start); g.setEndDate(end); g.setStatus(com.granacerta.modules.goal.domain.enums.GoalStatus.ACTIVE);
        g.setCreatedAt(java.time.LocalDateTime.now()); g.setUpdatedAt(java.time.LocalDateTime.now()); em.persist(g);
    }

    private BigDecimal money(String value) { return new BigDecimal(value).setScale(2); }
}

