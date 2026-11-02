package com.granacerta.unit.application;

import com.granacerta.modules.category.domain.entity.Category;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.exception.CategoryNotFoundException;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.invoice.domain.resolve.InvoiceResolver;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.exception.InvalidTransactionAmountException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private FinancialAccountRepository financialAccountRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private InvoiceResolver invoiceResolver;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private FinancialAccount account;

    private CreateTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateTransactionUseCase(
                financialAccountRepository,
                categoryRepository,
                transactionRepository,
                invoiceResolver,
                invoiceRepository
        );
    }

    @Test
    void shouldCreateAndPersistManualExpenseWithoutCategory() {
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, new BigDecimal("100.00"), null, null);
        prepareDebitAccount(command);
        persistTransactionArgument();

        CreateTransactionResult result = useCase.execute(command);

        assertNotNull(result.id());
        assertEquals(command.userId(), result.userId());
        assertEquals(command.accountId(), result.accountId());
        assertEquals(command.categoryId(), result.categoryId());
        assertEquals(command.type(), result.type());
        assertEquals(command.amount(), result.amount());
        assertEquals(command.transactionDate(), result.transactionDate());
        assertEquals(command.description(), result.description());
        assertEquals(TransactionSource.MANUAL, result.source());
        verify(account).applyTransaction(org.mockito.ArgumentMatchers.argThat(transaction ->
                transaction.getSource() == TransactionSource.MANUAL
                        && transaction.getType() == TransactionType.EXPENSE
                        && transaction.getAmount().compareTo(command.amount()) == 0));
        verify(transactionRepository).save(any(Transaction.class));
        verify(financialAccountRepository).save(account);
        verifyNoInteractions(invoiceResolver, invoiceRepository);
    }

    @Test
    void shouldCreateManualIncome() {
        CreateTransactionCommand command = command(
                null, TransactionType.INCOME, new BigDecimal("42.50"), null, null);
        prepareDebitAccount(command);
        persistTransactionArgument();

        CreateTransactionResult result = useCase.execute(command);

        assertEquals(TransactionType.INCOME, result.type());
        assertEquals(new BigDecimal("42.50"), result.amount());
        assertEquals(TransactionSource.MANUAL, result.source());
        verify(account).applyTransaction(any(Transaction.class));
        verify(transactionRepository).save(any(Transaction.class));
        verify(financialAccountRepository).save(account);
        verifyNoInteractions(invoiceResolver, invoiceRepository);
    }

    @Test
    void shouldValidateProvidedCategoryForActiveUserAndPersistTransaction() {
        UUID categoryId = UUID.randomUUID();
        CreateTransactionCommand command = command(
                categoryId, TransactionType.EXPENSE, new BigDecimal("55.00"), null, null);
        prepareDebitAccount(command);
        when(categoryRepository.findByIdAndUserIdAndStatus(
                categoryId, command.userId(), CategoryStatus.ACTIVE))
                .thenReturn(Optional.of(mock(Category.class)));
        persistTransactionArgument();

        CreateTransactionResult result = useCase.execute(command);

        assertEquals(categoryId, result.categoryId());
        verify(categoryRepository).findByIdAndUserIdAndStatus(
                categoryId, command.userId(), CategoryStatus.ACTIVE);
        verify(transactionRepository).save(any(Transaction.class));
        verify(financialAccountRepository).save(account);
    }

    @Test
    void shouldRejectMissingInactiveOrOtherUsersAccountAsNotFound() {
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, new BigDecimal("20.00"), null, null);
        when(financialAccountRepository.findByIdAndUserIdAndStatusForUpdate(
                command.accountId(), command.userId(), FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(FinancialAccountNotFoundException.class, () -> useCase.execute(command));

        verify(financialAccountRepository, never()).findByIdAndUserIdAndActiveTrue(any(), any(), any());
        verify(transactionRepository, never()).save(any());
        verify(financialAccountRepository, never()).save(any());
        verifyNoInteractions(categoryRepository, invoiceResolver, invoiceRepository);
    }

    @Test
    void shouldRejectCategoryNotFoundForUserWithoutApplyingOrSavingTransaction() {
        UUID categoryId = UUID.randomUUID();
        CreateTransactionCommand command = command(
                categoryId, TransactionType.EXPENSE, new BigDecimal("20.00"), null, null);
        prepareDebitAccount(command);
        when(categoryRepository.findByIdAndUserIdAndStatus(
                categoryId, command.userId(), CategoryStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> useCase.execute(command));

        verify(categoryRepository).findByIdAndUserIdAndStatus(
                categoryId, command.userId(), CategoryStatus.ACTIVE);
        verify(account, never()).applyTransaction(any());
        verify(transactionRepository, never()).save(any());
        verify(financialAccountRepository, never()).save(any());
        verifyNoInteractions(invoiceResolver, invoiceRepository);
    }

    @Test
    void shouldRejectNonPositiveAmountWithoutSavingOrApplyingEffects() {
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, BigDecimal.ZERO, null, null);
        prepareDebitAccount(command);

        assertThrows(InvalidTransactionAmountException.class, () -> useCase.execute(command));

        verify(account, never()).applyTransaction(any());
        verify(transactionRepository, never()).save(any());
        verify(financialAccountRepository, never()).save(any());
        verifyNoInteractions(invoiceResolver, invoiceRepository);
    }

    @Test
    void shouldRejectRecurrenceIdWithoutOccurrenceDateWithoutSaving() {
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, new BigDecimal("30.00"), UUID.randomUUID(), null);
        prepareDebitAccount(command);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));

        verify(account, never()).applyTransaction(any());
        verify(transactionRepository, never()).save(any());
        verify(financialAccountRepository, never()).save(any());
    }

    @Test
    void shouldCreateManualTransactionWhenOnlyOccurrenceDateIsProvided() {
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, new BigDecimal("30.00"), null, LocalDate.of(2026, 9, 22));
        prepareDebitAccount(command);
        persistTransactionArgument();

        CreateTransactionResult result = useCase.execute(command);

        assertEquals(TransactionSource.MANUAL, result.source());
        verify(account).applyTransaction(org.mockito.ArgumentMatchers.argThat(transaction ->
                transaction.getSource() == TransactionSource.MANUAL
                        && transaction.getRecurrenceId() == null
                        && transaction.getRecurrenceOccurrenceDate() == null));
        verify(transactionRepository).save(any(Transaction.class));
        verify(financialAccountRepository).save(account);
    }

    @Test
    void shouldCreateRecurrenceTransactionWhenBothRecurrenceFieldsAreProvided() {
        UUID recurrenceId = UUID.randomUUID();
        LocalDate occurrenceDate = LocalDate.of(2026, 9, 22);
        CreateTransactionCommand command = command(
                null, TransactionType.EXPENSE, new BigDecimal("30.00"), recurrenceId, occurrenceDate);
        prepareDebitAccount(command);
        persistTransactionArgument();

        CreateTransactionResult result = useCase.execute(command);

        assertEquals(TransactionSource.RECURRENCE, result.source());
        verify(account).applyTransaction(org.mockito.ArgumentMatchers.argThat(transaction ->
                transaction.getSource() == TransactionSource.RECURRENCE
                        && recurrenceId.equals(transaction.getRecurrenceId())
                        && occurrenceDate.equals(transaction.getRecurrenceOccurrenceDate())));
        verify(transactionRepository).save(any(Transaction.class));
        verify(financialAccountRepository).save(account);
    }

    @Test
    void shouldRejectIncomeForCreditAccountBeforeSaving() {
        CreateTransactionCommand command = command(
                null, TransactionType.INCOME, new BigDecimal("30.00"), null, null);
        prepareCreditAccount(command);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(any());
        verify(financialAccountRepository, never()).save(any());
        verifyNoInteractions(invoiceResolver, invoiceRepository);
    }

    private void prepareDebitAccount(CreateTransactionCommand command) {
        when(financialAccountRepository.findByIdAndUserIdAndStatusForUpdate(
                command.accountId(), command.userId(), FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.of(account));
        lenient().when(account.getType()).thenReturn(FinancialAccountType.BANK);
    }

    private void prepareCreditAccount(CreateTransactionCommand command) {
        when(financialAccountRepository.findByIdAndUserIdAndStatusForUpdate(
                command.accountId(), command.userId(), FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.of(account));
        lenient().when(account.getType()).thenReturn(FinancialAccountType.CREDIT);
    }

    private void persistTransactionArgument() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> {
                    Transaction transaction = invocation.getArgument(0);
                    // Emula o identificador gerado pela persistência ao inserir a entidade.
                    if (transaction.getId() == null) {
                        transaction.setId(UUID.randomUUID());
                    }
                    return transaction;
                });
    }

    private CreateTransactionCommand command(
            UUID categoryId,
            TransactionType type,
            BigDecimal amount,
            UUID recurrenceId,
            LocalDate recurrenceOccurrenceDate
    ) {
        return new CreateTransactionCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                categoryId,
                type,
                amount,
                LocalDate.of(2026, 9, 22),
                "Transação de teste",
                recurrenceId,
                recurrenceOccurrenceDate,
                TransactionStatus.POSTED
        );
    }
}
