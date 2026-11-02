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
import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;
import com.granacerta.modules.invoice.application.usecase.CreateInvoiceCommand;
import com.granacerta.modules.invoice.domain.resolve.InvoiceResolver;
import com.granacerta.modules.invoice.infra.persistence.adapter.InvoiceRepositoryImpl;
import com.granacerta.modules.invoice.infra.persistence.mapper.InvoiceEntityMapperImpl;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transaction.infra.persistence.adapter.TransactionRepositoryImpl;
import com.granacerta.modules.transaction.infra.persistence.mapper.TransactionEntityMapperImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

@DataJpaTest
@Import({FinancialAccountImpl.class, FinancialAccountMapperImpl.class,
        InvoiceRepositoryImpl.class, InvoiceEntityMapperImpl.class,
        TransactionRepositoryImpl.class, TransactionEntityMapperImpl.class,
        CreditCardPurchaseIdempotencyIntegrationTest.TestBeans.class})
class CreditCardPurchaseIdempotencyIntegrationTest {

    @Autowired private FinancialAccountRepository accountRepository;
    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private CreateTransactionUseCase createTransactionUseCase;
    @Autowired private EntityManager entityManager;

    @Test
    void sameRequestKeyPersistsAndCountsThePurchaseOnlyOnce() {
        UUID userId = UUID.randomUUID();
        FinancialAccount account = accountRepository.save(new FinancialAccount(
                "Card", null, userId, null, FinancialAccountType.CREDIT,
                BigDecimal.ZERO, BigDecimal.ZERO, FinancialAccountStatus.ACTIVE,
                FinancialAccountSource.MANUAL, null, LocalDateTime.now(), null,
                25, 5, new BigDecimal("1000.00"), new BigDecimal("1000.00")));
        UUID requestKey = UUID.randomUUID();
        CreateTransactionCommand command = new CreateTransactionCommand(
                userId, account.getId(), null, TransactionType.EXPENSE,
                new BigDecimal("100.00"), LocalDate.of(2026, 10, 24), "Purchase",
                null, null, TransactionStatus.POSTED, requestKey);

        CreateTransactionResult first = createTransactionUseCase.execute(command);
        CreateTransactionResult retry = createTransactionUseCase.execute(command);

        assertEquals(first.id(), retry.id());
        assertEquals(TransactionStatus.POSTED, transactionRepository.findByAccountIdAndIdempotencyKey(
                account.getId(), requestKey).orElseThrow().getStatus());
        assertEquals(new BigDecimal("100.00"), invoiceRepository.findByAccountIdAndPeriod(
                account.getId(), LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25))
                .orElseThrow().getTotalAmount());
    }

    @Test
    void transitionedInvoiceStatusSurvivesPersistenceRoundTrip() {
        UUID accountId = UUID.randomUUID();
        Invoice invoice = Invoice.create(new CreateInvoiceCommand(
                UUID.randomUUID(), accountId, LocalDate.of(2026, 9, 26),
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 11, 5), BigDecimal.ZERO));
        invoice.transitionStatus(InvoiceStatus.CLOSED);
        invoiceRepository.save(invoice);

        entityManager.flush();
        entityManager.clear();

        Invoice recovered = invoiceRepository.findByAccountIdAndPeriod(accountId,
                LocalDate.of(2026, 9, 26), LocalDate.of(2026, 10, 25)).orElseThrow();
        assertEquals(InvoiceStatus.CLOSED, recovered.getStatus());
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
        CreateTransactionUseCase createTransactionUseCase(
                FinancialAccountRepository accountRepository,
                CategoryRepository categoryRepository,
                TransactionRepository transactionRepository,
                InvoiceResolver invoiceResolver,
                InvoiceRepository invoiceRepository
        ) {
            return new CreateTransactionUseCase(accountRepository, categoryRepository,
                    transactionRepository, invoiceResolver, invoiceRepository);
        }
    }
}
