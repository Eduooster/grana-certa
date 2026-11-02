package com.granacerta;

import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountSource;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialAccount.infra.persistence.adapter.FinancialAccountImpl;
import com.granacerta.modules.financialAccount.infra.persistence.mapper.FinancialAccountMapperImpl;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.resolve.InvoiceResolver;
import com.granacerta.modules.invoice.infra.persistence.adapter.InvoiceRepositoryImpl;
import com.granacerta.modules.invoice.infra.persistence.mapper.InvoiceEntityMapperImpl;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DataJpaTest
@Import({FinancialAccountImpl.class, FinancialAccountMapperImpl.class,
        InvoiceRepositoryImpl.class, InvoiceEntityMapperImpl.class,
        CreateCreditCardTransactionAtomicityIntegrationTest.TestBeans.class})
class CreateCreditCardTransactionAtomicityIntegrationTest {

    @Autowired private FinancialAccountRepository financialAccountRepository;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private CreateTransactionUseCase createTransactionUseCase;

    @BeforeEach
    void resetTransactionRepositoryMock() {
        reset(transactionRepository);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void rollsBackNewInvoiceWhenTransactionPersistenceFails() {
        UUID userId = UUID.randomUUID();
        FinancialAccount account = new FinancialAccount(
                "Card", null, userId, null, FinancialAccountType.CREDIT,
                BigDecimal.ZERO, BigDecimal.ZERO, FinancialAccountStatus.ACTIVE,
                FinancialAccountSource.MANUAL, null, LocalDateTime.now(), null,
                25, 5, new BigDecimal("1000.00"), new BigDecimal("1000.00"));
        account = financialAccountRepository.save(account);

        when(transactionRepository.save(any())).thenThrow(new IllegalStateException("simulated transaction failure"));
        FinancialAccount savedAccount = account;
        CreateTransactionCommand command = new CreateTransactionCommand(
                userId, savedAccount.getId(), null, TransactionType.EXPENSE,
                new BigDecimal("100.00"), LocalDate.of(2026, 10, 24), "Purchase",
                null, null, TransactionStatus.POSTED, UUID.randomUUID());

        assertThrows(IllegalStateException.class, () -> createTransactionUseCase.execute(command));

        assertTrue(invoiceRepository.findByAccountIdAndPeriod(savedAccount.getId(),
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)).isEmpty());
        verify(transactionRepository).save(any());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void sumsPurchasesForNewAndExistingInvoiceAndRejectsIncome() {
        UUID userId = UUID.randomUUID();
        FinancialAccount account = saveCreditAccount(userId);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        createTransaction(userId, account.getId(), TransactionType.EXPENSE, "100.00", "first");
        createTransaction(userId, account.getId(), TransactionType.EXPENSE, "50.00", "second");
        assertThrows(IllegalArgumentException.class,
                () -> createTransaction(userId, account.getId(), TransactionType.INCOME, "20.00", "income"));

        Invoice invoice = invoiceRepository.findByAccountIdAndPeriod(account.getId(),
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)).orElseThrow();
        assertEquals(new BigDecimal("150.00"), invoice.getTotalAmount());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void rollsBackInvoiceIncrementWhenTransactionPersistenceFails() {
        UUID userId = UUID.randomUUID();
        FinancialAccount account = saveCreditAccount(userId);
        Invoice existing = invoiceRepository.save(Invoice.create(new CreateInvoiceCommand(
                userId, account.getId(), LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5), BigDecimal.ZERO)));
        when(transactionRepository.save(any())).thenThrow(new IllegalStateException("simulated transaction failure"));

        assertThrows(IllegalStateException.class,
                () -> createTransaction(userId, account.getId(), TransactionType.EXPENSE, "100.00", "failed"));

        Invoice unchanged = invoiceRepository.findByAccountIdAndPeriod(account.getId(),
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)).orElseThrow();
        assertEquals(existing.getId(), unchanged.getId());
        assertEquals(new BigDecimal("0.00"), unchanged.getTotalAmount());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentPurchasesDoNotLoseInvoiceTotalUpdates() throws Exception {
        UUID userId = UUID.randomUUID();
        FinancialAccount account = saveCreditAccount(userId);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> first = executor.submit(() -> executeAfter(start, userId, account.getId(), "50.00", "first"));
            Future<?> second = executor.submit(() -> executeAfter(start, userId, account.getId(), "30.00", "second"));
            start.countDown();
            first.get(15, TimeUnit.SECONDS);
            second.get(15, TimeUnit.SECONDS);
        }

        Invoice invoice = invoiceRepository.findByAccountIdAndPeriod(account.getId(),
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)).orElseThrow();
        assertEquals(new BigDecimal("80.00"), invoice.getTotalAmount());
    }

    private FinancialAccount saveCreditAccount(UUID userId) {
        FinancialAccount account = new FinancialAccount(
                "Card", null, userId, null, FinancialAccountType.CREDIT,
                BigDecimal.ZERO, BigDecimal.ZERO, FinancialAccountStatus.ACTIVE,
                FinancialAccountSource.MANUAL, null, LocalDateTime.now(), null,
                25, 5, new BigDecimal("1000.00"), new BigDecimal("1000.00"));
        return financialAccountRepository.save(account);
    }

    private void executeAfter(CountDownLatch start, UUID userId, UUID accountId, String amount, String description) {
        try {
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to start concurrent transaction");
            }
            createTransaction(userId, accountId, TransactionType.EXPENSE, amount, description);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }

    private void createTransaction(UUID userId, UUID accountId, TransactionType type, String amount, String description) {
        createTransactionUseCase.execute(new CreateTransactionCommand(
                userId, accountId, null, type, new BigDecimal(amount),
                LocalDate.of(2026, 10, 24), description, null, null, TransactionStatus.POSTED,
                type == TransactionType.EXPENSE ? UUID.randomUUID() : null));
    }

    @TestConfiguration
    static class TestBeans {
        @Bean
        InvoiceResolver invoiceResolver(InvoiceRepository invoiceRepository) {
            return new InvoiceResolver(invoiceRepository);
        }

        @Bean
        @Primary
        CategoryRepository categoryRepository() {
            return mock(CategoryRepository.class);
        }

        @Bean
        @Primary
        TransactionRepository transactionRepository() {
            return mock(TransactionRepository.class);
        }

        @Bean
        CreateTransactionUseCase createTransactionUseCase(
                FinancialAccountRepository financialAccountRepository,
                CategoryRepository categoryRepository,
                TransactionRepository transactionRepository,
                InvoiceResolver invoiceResolver,
                InvoiceRepository invoiceRepository
        ) {
            return new CreateTransactionUseCase(financialAccountRepository, categoryRepository,
                    transactionRepository, invoiceResolver, invoiceRepository);
        }
    }
}
