package com.granacerta;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountSource;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialAccount.infra.persistence.adapter.FinancialAccountImpl;
import com.granacerta.modules.financialAccount.infra.persistence.mapper.FinancialAccountMapperImpl;
import com.granacerta.modules.invoice.infra.persistence.adapter.InvoiceRepositoryImpl;
import com.granacerta.modules.invoice.infra.persistence.mapper.InvoiceEntityMapperImpl;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.infra.persistence.adapter.TransactionRepositoryImpl;
import com.granacerta.modules.transaction.infra.persistence.mapper.TransactionEntityMapperImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doAnswer;

/**
 * Real persistence and independent transactions on the existing embedded H2 infrastructure.
 * These scenarios must also be run against PostgreSQL before drawing conclusions about its locks.
 */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({FinancialAccountImpl.class, FinancialAccountMapperImpl.class,
        InvoiceRepositoryImpl.class, InvoiceEntityMapperImpl.class,
        TransactionRepositoryImpl.class, TransactionEntityMapperImpl.class,
        CreditCardPurchaseIdempotencyIntegrationTest.TestBeans.class})
class InvoicePurchaseIntegrationTest {

    @MockitoSpyBean private FinancialAccountRepository accountRepository;
    @Autowired private CreateTransactionUseCase createTransactionUseCase;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private JdbcTemplate jdbc;

    private TransactionTemplate transactions;
    private FinancialAccount account;

    @BeforeEach
    void createCommittedAccount() {
        transactions = new TransactionTemplate(transactionManager);
        transactions.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactions.setTimeout(15);
        account = transactions.execute(status -> accountRepository.save(new FinancialAccount(
                "Card", null, UUID.randomUUID(), null, FinancialAccountType.CREDIT,
                BigDecimal.ZERO, BigDecimal.ZERO, FinancialAccountStatus.ACTIVE,
                FinancialAccountSource.MANUAL, null, LocalDateTime.now(), null,
                10, 20, new BigDecimal("1000.00"), new BigDecimal("1000.00"))));
    }

    @AfterEach
    void removeOnlyThisTestsCommittedData() {
        if (account != null) {
            transactions.executeWithoutResult(status -> {
                jdbc.update("delete from grana_certa_transactions where account_id = ?", account.getId());
                jdbc.update("delete from grana_certa_invoice where account_id = ?", account.getId());
                jdbc.update("delete from grana_certa_financial_account where id = ?", account.getId());
            });
        }
    }

    @Test
    void purchaseOf400ConsumesAvailableLimitOnlyOnceOnRetry() {
        CreateTransactionCommand command = purchase("400.00");

        CreateTransactionResult first = createTransactionUseCase.execute(command);
        assertFinancialState(1, "400.00", "600.00");

        CreateTransactionResult retry = createTransactionUseCase.execute(command);

        assertEquals(first.id(), retry.id());
        assertFinancialState(1, "400.00", "600.00");
        assertEquals(1L, countTransactionsForKey(command.idempotencyKey()));
    }

    @Test
    void purchasesWaitingForAccountLockDoNotOverwriteConsumedCredit() throws Exception {
        CyclicBarrier beforeLock = new CyclicBarrier(2);
        doAnswer(invocation -> {
            // Both requests reach the lock before either purchase can commit.
            beforeLock.await(5, TimeUnit.SECONDS);
            return invocation.callRealMethod();
        }).when(accountRepository).findByIdAndUserIdAndStatusForUpdate(
                account.getId(), account.getUserId(), FinancialAccountStatus.ACTIVE);

        runConcurrently(() -> createTransactionUseCase.execute(purchase("400.00")),
                () -> createTransactionUseCase.execute(purchase("400.00")));

        assertFinancialState(2, "800.00", "200.00");
    }

    @Test
    void sequentialPurchasesWithDifferentKeysReuseOneInvoice() {
        CreateTransactionCommand first = purchase("50.00");
        CreateTransactionCommand second = purchase("30.00");

        CreateTransactionResult firstResult = createTransactionUseCase.execute(first);
        CreateTransactionResult secondResult = createTransactionUseCase.execute(second);

        assertNotEquals(firstResult.id(), secondResult.id());
        assertCommittedPurchases(first, second);
    }

    @Test
    void concurrentPurchasesPersistOnceEachAndShareOneInvoice() throws Exception {
        CreateTransactionCommand first = purchase("50.00");
        CreateTransactionCommand second = purchase("30.00");

        runConcurrently(() -> createTransactionUseCase.execute(first),
                () -> createTransactionUseCase.execute(second));

        assertCommittedPurchases(first, second);
    }

    @Test
    void concurrentRejectedPurchaseLeavesOnlySuccessfulFinancialEffects() throws Exception {
        CreateTransactionCommand successful = purchase("80.00");
        CreateTransactionCommand rejected = purchase("1100.00");

        // Either ordering must have the same result: 1100 exceeds even the original limit.
        runConcurrently(() -> createTransactionUseCase.execute(successful), () -> {
            IllegalStateException failure = assertThrows(IllegalStateException.class,
                    () -> createTransactionUseCase.execute(rejected));
            assertEquals("Insufficient available credit limit", failure.getMessage());
            return null;
        });

        assertFinancialState(1, "80.00", "920.00");
        assertEquals(1L, countTransactionsForKey(successful.idempotencyKey()));
        assertEquals(0L, countTransactionsForKey(rejected.idempotencyKey()));
    }

    @Test
    void rejectedFirstPurchaseRollsBackNewInvoiceAndPreservesLimit() {
        CreateTransactionCommand rejected = purchase("1100.00");

        assertThrows(IllegalStateException.class, () -> createTransactionUseCase.execute(rejected));

        assertEquals(0L, jdbc.queryForObject(
                "select count(*) from grana_certa_invoice where account_id = ?", Long.class, account.getId()));
        assertEquals(0L, jdbc.queryForObject(
                "select count(*) from grana_certa_transactions where account_id = ?", Long.class, account.getId()));
        assertMoney("1000.00", jdbc.queryForObject(
                "select available_credit_limit from grana_certa_financial_account where id = ?",
                BigDecimal.class, account.getId()));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void persistenceFailureRollsBackInvoiceAndLimitChanges(boolean existingInvoice) {
        UUID previousInvoiceId = null;
        if (existingInvoice) {
            createTransactionUseCase.execute(purchase("80.00"));
            previousInvoiceId = jdbc.queryForObject(
                    "select id from grana_certa_invoice where account_id = ?", UUID.class, account.getId());
        }
        CreateTransactionCommand valid = purchase("30.00");
        // description is VARCHAR(255): failure occurs at flush/commit after financial effects.
        CreateTransactionCommand invalid = new CreateTransactionCommand(valid.userId(), valid.accountId(),
                null, valid.type(), valid.amount(), valid.transactionDate(), "x".repeat(256),
                null, null, valid.status(), valid.idempotencyKey());

        assertThrows(DataIntegrityViolationException.class, () -> createTransactionUseCase.execute(invalid));

        assertEquals(0L, countTransactionsForKey(invalid.idempotencyKey()));
        if (existingInvoice) {
            assertFinancialState(1, "80.00", "920.00");
            assertEquals(previousInvoiceId, jdbc.queryForObject(
                    "select id from grana_certa_invoice where account_id = ?", UUID.class, account.getId()));
        } else {
            assertEquals(0L, jdbc.queryForObject(
                    "select count(*) from grana_certa_invoice where account_id = ?", Long.class, account.getId()));
            assertEquals(0L, jdbc.queryForObject(
                    "select count(*) from grana_certa_transactions where account_id = ?", Long.class, account.getId()));
            assertMoney("1000.00", jdbc.queryForObject(
                    "select available_credit_limit from grana_certa_financial_account where id = ?",
                    BigDecimal.class, account.getId()));
        }
    }

    private void assertCommittedPurchases(CreateTransactionCommand first, CreateTransactionCommand second) {
        assertNotEquals(first.idempotencyKey(), second.idempotencyKey());
        assertFinancialState(2, "80.00", "920.00");
        assertEquals(1L, countTransactionsForKey(first.idempotencyKey()));
        assertEquals(1L, countTransactionsForKey(second.idempotencyKey()));
        assertEquals(2L, jdbc.queryForObject("""
                select count(*) from grana_certa_transactions t
                join grana_certa_invoice i on i.id = t.invoice_id
                where t.account_id = ? and i.account_id = ?
                  and i.opening_date = ? and i.closing_date = ?
                """, Long.class, account.getId(), account.getId(),
                LocalDate.of(2026, 9, 11), LocalDate.of(2026, 10, 10)));
    }

    private void assertFinancialState(long purchases, String total, String available) {
        // JDBC reads committed rows without relying on a JPA first-level cache.
        assertEquals(1L, jdbc.queryForObject(
                "select count(*) from grana_certa_invoice where account_id = ?", Long.class, account.getId()));
        assertEquals(purchases, jdbc.queryForObject(
                "select count(*) from grana_certa_transactions where account_id = ?", Long.class, account.getId()));
        assertMoney(total, jdbc.queryForObject(
                "select total_amount from grana_certa_invoice where account_id = ?", BigDecimal.class, account.getId()));
        assertMoney(total, jdbc.queryForObject(
                "select sum(amount) from grana_certa_transactions where account_id = ?", BigDecimal.class, account.getId()));
        assertMoney(available, jdbc.queryForObject(
                "select available_credit_limit from grana_certa_financial_account where id = ?",
                BigDecimal.class, account.getId()));
        assertMoney("1000.00", jdbc.queryForObject(
                "select credit_limit from grana_certa_financial_account where id = ?",
                BigDecimal.class, account.getId()));
        assertMoney("0.00", jdbc.queryForObject(
                "select balance from grana_certa_financial_account where id = ?", BigDecimal.class, account.getId()));
    }

    private long countTransactionsForKey(UUID key) {
        return jdbc.queryForObject("""
                select count(*) from grana_certa_transactions
                where account_id = ? and idempotency_key = ?
                """, Long.class, account.getId(), key);
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    private CreateTransactionCommand purchase(String amount) {
        return new CreateTransactionCommand(account.getUserId(), account.getId(), null,
                TransactionType.EXPENSE, new BigDecimal(amount), LocalDate.of(2026, 10, 10),
                "Purchase", null, null, TransactionStatus.POSTED, UUID.randomUUID());
    }

    private void runConcurrently(Callable<?> first, Callable<?> second) throws Exception {
        CyclicBarrier ready = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Future<?> firstFuture = null;
        Future<?> secondFuture = null;
        try {
            firstFuture = executor.submit(() -> executeAfterBarrier(ready, first));
            secondFuture = executor.submit(() -> executeAfterBarrier(ready, second));
            firstFuture.get(20, TimeUnit.SECONDS);
            secondFuture.get(20, TimeUnit.SECONDS);
        } finally {
            if (firstFuture != null) firstFuture.cancel(true);
            if (secondFuture != null) secondFuture.cancel(true);
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(20, TimeUnit.SECONDS), "Purchase workers did not finish");
        }
    }

    private Object executeAfterBarrier(CyclicBarrier ready, Callable<?> operation) throws Exception {
        // The barrier is before account locking; placing it after the lock would deadlock.
        // Each call to the Spring-proxied use case starts an independent transaction
        // and obtains its own transaction-bound EntityManager. Exceptions are asserted
        // only after that proxy has completed rollback.
        try {
            ready.await(5, TimeUnit.SECONDS);
            return operation.call();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw exception;
        }
    }
}
