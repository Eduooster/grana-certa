package com.granacerta.integration;

import com.granacerta.integration.support.AbstractPostgresIntegrationTest;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountSource;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialAccount.infra.persistence.entity.FinancialAccountEntity;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.infra.persistence.entity.InvoiceEntity;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.infra.persistence.entity.TransactionEntity;
import com.granacerta.modules.user.domain.enums.UserRole;
import com.granacerta.modules.user.infra.persistence.entity.UserEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aopalliance.intercept.MethodInterceptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.awaitility.Awaitility.await;

@Timeout(45)
@Import(CreditCardPurchaseIT.ObservationConfiguration.class)
class CreditCardPurchaseIT extends AbstractPostgresIntegrationTest {

    private static final LocalDate PURCHASE_DATE = LocalDate.of(2026, 10, 24);
    private static final LocalDate OPENING_DATE = LocalDate.of(2026, 9, 26);
    private static final LocalDate CLOSING_DATE = LocalDate.of(2026, 10, 25);
    private static final String INSUFFICIENT_LIMIT = "Insufficient available credit limit";

    @Autowired private CreateTransactionUseCase useCase;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ExecutionObserver observer;
    @PersistenceContext private EntityManager entityManager;

    private Fixture fixture;
    private String failureTrigger;

    @Test
    void rollsBackNewInvoiceAndAllFinancialEffectsWhenInvoiceUpdateFails() {
        createCard("3000.00");
        installInvoiceFailureTrigger();
        Observation observation = new Observation();

        Throwable failure = catchThrowable(() -> purchase(command("400.00", UUID.randomUUID()), observation));

        assertThat(failure).isNotNull();
        assertThat(failure).hasStackTraceContaining("IT_INVOICE_UPDATE_FAILURE");
        assertThat(rootCause(failure)).isInstanceOf(SQLException.class);
        assertThat(((SQLException) rootCause(failure)).getSQLState()).isEqualTo("P0001");
        // These are references returned by the REAL adapters, observed without replacing any call.
        // The trigger rejects UPDATE 0 -> 400, after invoice creation and credit consumption.
        assertThat(observation.invoice).isNotNull();
        assertThat(observation.invoice.getTotalAmount()).isEqualByComparingTo("400.00");
        assertThat(observation.account.getAvailableCreditLimit()).isEqualByComparingTo("2600.00");

        State state = readState();
        assertAccount(state, "3000.00", "3000.00");
        assertThat(state.transactions()).isEmpty();
        assertThat(state.invoices()).isEmpty();
    }

    @Test
    void rollsBackExistingInvoiceWhenCreditConsumptionRejectsThePurchase() {
        createCard("1000.00");
        UUID invoiceId = createEmptyOpenInvoice();
        Observation observation = new Observation();

        Throwable failure = catchThrowable(() -> purchase(command("1200.00", UUID.randomUUID()), observation));

        assertThat(failure).isExactlyInstanceOf(IllegalStateException.class).hasMessage(INSUFFICIENT_LIMIT);
        // Proves the flow passed addPurchaseAmount before consumeCreditLimit rejected it.
        assertThat(observation.invoice).isNotNull();
        assertThat(observation.invoice.getId()).isEqualTo(invoiceId);
        assertThat(observation.invoice.getTotalAmount()).isEqualByComparingTo("1200.00");

        State state = readState();
        assertAccount(state, "1000.00", "1000.00");
        assertThat(state.transactions()).isEmpty();
        assertInvoice(state, "0.00");
        assertThat(state.invoices().getFirst().getId()).isEqualTo(invoiceId);
    }

    @Test
    void pessimisticAccountLockAllowsOnlyOneOfTwoPurchasesCompetingForCredit() throws Exception {
        createCard("1000.00");
        CreateTransactionCommand firstCommand = command("700.00", UUID.randomUUID());
        CreateTransactionCommand secondCommand = command("700.00", UUID.randomUUID());

        ConcurrentResults results = contendingPurchases(firstCommand, secondCommand);

        assertThat(results.first().failure()).isNull();
        assertThat(results.first().result()).isNotNull();
        assertThat(results.second().result()).isNull();
        assertThat(results.second().failure()).isExactlyInstanceOf(IllegalStateException.class)
                .hasMessage(INSUFFICIENT_LIMIT);

        State state = readState();
        assertAccount(state, "300.00", "1000.00");
        assertInvoice(state, "700.00");
        assertPurchase(state, results.first().result(), firstCommand);
    }

    @Test
    void concurrentIdenticalRequestsReturnTheSamePurchaseAndApplyItsEffectsOnce() throws Exception {
        createCard("3000.00");
        CreateTransactionCommand command = command("400.00", UUID.randomUUID());

        String constraint = jdbc.queryForObject("""
                SELECT pg_get_constraintdef(oid)
                FROM pg_constraint
                WHERE conrelid = 'grana_certa_transactions'::regclass
                  AND conname = 'uk_transaction_account_idempotency_key' AND contype = 'u'
                """, String.class);
        assertThat(constraint).isEqualTo("UNIQUE (account_id, idempotency_key)");

        ConcurrentResults results = contendingPurchases(command, command);

        assertThat(results.first().failure()).isNull();
        assertThat(results.second().failure()).isNull();
        assertThat(results.first().result()).isNotNull();
        assertThat(results.second().result()).isNotNull();
        assertThat(results.second().result().id()).isEqualTo(results.first().result().id());

        State state = readState();
        assertAccount(state, "2600.00", "3000.00");
        assertInvoice(state, "400.00");
        assertPurchase(state, results.first().result(), command);
        assertThat(results.first().result().createdAt())
                .as("the initial response returns the creation timestamp actually persisted")
                .isEqualTo(state.transactions().getFirst().getCreatedAt());
        assertThat(results.second().result().createdAt())
                .as("the retry returns the same persisted creation timestamp")
                .isEqualTo(state.transactions().getFirst().getCreatedAt());
        // Check the complete response only after proving that persisted financial effects
        // occurred once. Metadata divergence must not hide a duplicate charge (or vice versa).
        assertThat(results.second().result()).as("both responses describe the same persisted operation")
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .isEqualTo(results.first().result());
    }

    private ConcurrentResults contendingPurchases(CreateTransactionCommand firstCommand,
                                                  CreateTransactionCommand secondCommand) throws Exception {
        LockGate gate = new LockGate();
        Observation first = new Observation();
        first.gate = gate;
        Observation second = new Observation();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Attempt> firstFuture = executor.submit(() -> attempt(firstCommand, first));
            assertThat(gate.acquired.await(10, TimeUnit.SECONDS))
                    .as("first purchase acquired the real JPA account lock").isTrue();
            Future<Attempt> secondFuture = executor.submit(() -> attempt(secondCommand, second));
            assertThat(second.started.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(first.backendPid).isNotEqualTo(second.backendPid);

            // Do not release the first transaction until PostgreSQL reports the second
            // SELECT FOR UPDATE waiting for its lock. A pair of sequential calls cannot pass.
            await().atMost(Duration.ofSeconds(5)).pollInterval(Duration.ofMillis(25)).untilAsserted(() -> {
                Boolean blocked = jdbc.queryForObject("""
                        SELECT EXISTS (
                            SELECT 1 FROM pg_stat_activity
                            WHERE pid = ? AND wait_event_type = 'Lock'
                              AND ? = ANY(pg_blocking_pids(pid))
                              AND query ILIKE '%grana_certa_financial_account%'
                              AND query ILIKE '%for%update%'
                        )
                        """, Boolean.class, second.backendPid, first.backendPid);
                assertThat(blocked).as("PostgreSQL confirms contention on the account SELECT FOR UPDATE").isTrue();
            });
            assertThat(firstFuture.isDone()).isFalse();
            assertThat(secondFuture.isDone()).isFalse();
            gate.release.countDown();
            return new ConcurrentResults(firstFuture.get(15, TimeUnit.SECONDS),
                    secondFuture.get(15, TimeUnit.SECONDS));
        } finally {
            gate.release.countDown();
            executor.shutdownNow();
            assertThat(executor.awaitTermination(5, TimeUnit.SECONDS))
                    .as("purchase workers terminated before fixture cleanup").isTrue();
        }
    }

    private Attempt attempt(CreateTransactionCommand command, Observation observation) {
        try {
            return new Attempt(purchase(command, observation), null);
        } catch (RuntimeException failure) {
            return new Attempt(null, failure);
        }
    }

    private CreateTransactionResult purchase(CreateTransactionCommand command, Observation observation) {
        observation.beforeAccountQuery = () -> {
            // Called by the probe INSIDE the use case's own @Transactional boundary.
            // Supplying an outer test transaction here would mask a missing production boundary.
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isTrue();
            jdbc.execute("SET LOCAL lock_timeout = '10s'");
            jdbc.execute("SET LOCAL statement_timeout = '15s'");
            observation.backendPid = jdbc.queryForObject("SELECT pg_backend_pid()", Integer.class);
            observation.started.countDown();
        };
        observer.current.set(observation);
        try {
            return useCase.execute(command);
        } finally {
            observer.current.remove();
        }
    }

    private void createCard(String limit) {
        fixture = inNewTransaction(() -> {
            UserEntity user = UserEntity.builder().name("Integration user")
                    .email(UUID.randomUUID() + "@example.test").userRole(UserRole.USER).build();
            entityManager.persist(user);
            FinancialAccountEntity account = FinancialAccountEntity.builder()
                    .userId(user.getId()).name("Manual credit card").type(FinancialAccountType.CREDIT)
                    .source(FinancialAccountSource.MANUAL).status(FinancialAccountStatus.ACTIVE)
                    .balance(BigDecimal.ZERO).initialBalance(BigDecimal.ZERO)
                    .creditLimit(new BigDecimal(limit)).availableCreditLimit(new BigDecimal(limit))
                    .closingDay(25).dueDay(5).build();
            entityManager.persist(account);
            return new Fixture(user.getId(), account.getId());
        });
    }

    private UUID createEmptyOpenInvoice() {
        return inNewTransaction(() -> {
            InvoiceEntity invoice = new InvoiceEntity();
            invoice.setAccountId(fixture.accountId());
            invoice.setOpeningDate(OPENING_DATE);
            invoice.setClosingDate(CLOSING_DATE);
            invoice.setDueDate(LocalDate.of(2026, 11, 5));
            invoice.setReferenceMonth(YearMonth.of(2026, 11));
            invoice.setStatus(InvoiceStatus.OPEN);
            invoice.setTotalAmount(BigDecimal.ZERO);
            entityManager.persist(invoice);
            return invoice.getId();
        });
    }

    private CreateTransactionCommand command(String amount, UUID key) {
        return new CreateTransactionCommand(fixture.userId(), fixture.accountId(), null,
                TransactionType.EXPENSE, new BigDecimal(amount), PURCHASE_DATE,
                "Integration purchase", null, null, TransactionStatus.POSTED, key);
    }

    private State readState() {
        // The operation has committed/rolled back. No test transaction or previous first-level
        // cache exists here; REQUIRES_NEW obtains a fresh persistence context for verification.
        return inNewTransaction(() -> new State(
                entityManager.find(FinancialAccountEntity.class, fixture.accountId()),
                entityManager.createQuery("select i from InvoiceEntity i where i.accountId = :accountId", InvoiceEntity.class)
                        .setParameter("accountId", fixture.accountId()).getResultList(),
                entityManager.createQuery("select t from TransactionEntity t where t.accountId = :accountId", TransactionEntity.class)
                        .setParameter("accountId", fixture.accountId()).getResultList()));
    }

    private void assertAccount(State state, String available, String total) {
        assertThat(state.account()).isNotNull();
        assertThat(state.account().getAvailableCreditLimit()).isEqualByComparingTo(available);
        assertThat(state.account().getCreditLimit()).isEqualByComparingTo(total);
        assertThat(state.account().getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private void assertInvoice(State state, String total) {
        assertThat(state.invoices()).singleElement().satisfies(invoice -> {
            assertThat(invoice.getTotalAmount()).isEqualByComparingTo(total);
            assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.OPEN);
            assertThat(invoice.getOpeningDate()).isEqualTo(OPENING_DATE);
            assertThat(invoice.getClosingDate()).isEqualTo(CLOSING_DATE);
        });
    }

    private void assertPurchase(State state, CreateTransactionResult result, CreateTransactionCommand command) {
        assertThat(state.transactions()).singleElement().satisfies(transaction -> {
            assertThat(transaction.getId()).isEqualTo(result.id());
            assertThat(transaction.getIdempotencyKey()).isEqualTo(command.idempotencyKey());
            assertThat(transaction.getAmount()).isEqualByComparingTo(command.amount());
            assertThat(transaction.getAccountId()).isEqualTo(fixture.accountId());
            assertThat(transaction.getInvoiceId()).isEqualTo(state.invoices().getFirst().getId());
            assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.POSTED);
        });
    }

    private void installInvoiceFailureTrigger() {
        failureTrigger = "it_fail_invoice_" + fixture.accountId().toString().replace("-", "");
        jdbc.execute("""
                CREATE FUNCTION %s() RETURNS trigger LANGUAGE plpgsql AS $body$
                BEGIN
                    IF NEW.account_id = '%s'::uuid AND OLD.total_amount = 0 AND NEW.total_amount = 400 THEN
                        RAISE EXCEPTION 'IT_INVOICE_UPDATE_FAILURE: invoice update 0 -> 400' USING ERRCODE = 'P0001';
                    END IF;
                    RETURN NEW;
                END;
                $body$
                """.formatted(failureTrigger, fixture.accountId()));
        jdbc.execute("CREATE TRIGGER " + failureTrigger + " BEFORE UPDATE ON grana_certa_invoice "
                + "FOR EACH ROW EXECUTE FUNCTION " + failureTrigger + "()");
    }

    @AfterEach
    void cleanUp() {
        if (failureTrigger != null) {
            jdbc.execute("DROP TRIGGER IF EXISTS " + failureTrigger + " ON grana_certa_invoice");
            jdbc.execute("DROP FUNCTION IF EXISTS " + failureTrigger + "()");
        }
        if (fixture != null) {
            inNewTransaction(() -> {
                for (String entity : List.of("TransactionEntity", "InvoiceEntity")) {
                    entityManager.createQuery("delete from " + entity + " e where e.accountId = :accountId")
                            .setParameter("accountId", fixture.accountId()).executeUpdate();
                }
                entityManager.remove(entityManager.find(FinancialAccountEntity.class, fixture.accountId()));
                entityManager.remove(entityManager.find(UserEntity.class, fixture.userId()));
                return null;
            });
        }
    }

    private <T> T inNewTransaction(Supplier<T> action) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setTimeout(25);
        return transaction.execute(status -> action.get());
    }

    private Throwable rootCause(Throwable failure) {
        while (failure.getCause() != null) {
            failure = failure.getCause();
        }
        return failure;
    }

    private record Fixture(UUID userId, UUID accountId) { }
    private record State(FinancialAccountEntity account, List<InvoiceEntity> invoices,
                         List<TransactionEntity> transactions) { }
    private record Attempt(CreateTransactionResult result, RuntimeException failure) { }
    private record ConcurrentResults(Attempt first, Attempt second) { }

    private static class LockGate {
        final CountDownLatch acquired = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
    }

    private static class Observation {
        final CountDownLatch started = new CountDownLatch(1);
        int backendPid;
        FinancialAccount account;
        Invoice invoice;
        LockGate gate;
        Runnable beforeAccountQuery;
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ObservationConfiguration {
        @Bean
        static ExecutionObserver executionObserver() {
            return new ExecutionObserver();
        }
    }

    /** Test-only probes: every adapter invocation still executes against real JPA/PostgreSQL.
     * The gate pauses only AFTER the real account lock has been acquired, never in its place. */
    static class ExecutionObserver implements BeanPostProcessor {
        final ThreadLocal<Observation> current = new ThreadLocal<>();

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
            if (!(bean instanceof FinancialAccountRepository) && !(bean instanceof InvoiceRepository)) {
                return bean;
            }
            ProxyFactory proxy = new ProxyFactory(bean);
            proxy.addAdvice((MethodInterceptor) invocation -> {
                Observation observation = current.get();
                if (observation != null
                        && invocation.getMethod().getName().equals("findByIdAndUserIdAndStatusForUpdate")) {
                    observation.beforeAccountQuery.run();
                }
                Object result = invocation.proceed();
                if (observation != null && result instanceof Optional<?> optional && optional.isPresent()) {
                    if (invocation.getMethod().getName().equals("findByIdAndUserIdAndStatusForUpdate")) {
                        observation.account = (FinancialAccount) optional.get();
                        if (observation.gate != null) {
                            observation.gate.acquired.countDown();
                            if (!observation.gate.release.await(15, TimeUnit.SECONDS)) {
                                throw new IllegalStateException("Timed out releasing the test account lock gate");
                            }
                        }
                    } else if (invocation.getMethod().getName().equals("findByIdForUpdate")) {
                        observation.invoice = (Invoice) optional.get();
                    }
                }
                return result;
            });
            return proxy.getProxy();
        }
    }
}
