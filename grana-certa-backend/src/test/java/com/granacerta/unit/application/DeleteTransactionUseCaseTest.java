package com.granacerta.unit.application;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.application.usecase.DeleteTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.DeleteTransactionUseCase;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private FinancialAccountRepository financialAccountRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private FinancialAccount account;

    private DeleteTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeleteTransactionUseCase(
                transactionRepository,
                financialAccountRepository,
                invoiceRepository
        );
    }

    @Test
    void shouldThrowWhenTransactionDoesNotExist() {
        DeleteTransactionCommand command = command();
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(financialAccountRepository, invoiceRepository);
    }

    @Test
    void shouldThrowWhenTransactionIsInactive() {
        DeleteTransactionCommand command = command();
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(financialAccountRepository, invoiceRepository);
    }

    @Test
    void shouldNotAllowDeletingTransactionOwnedByAnotherUser() {
        // A consulta filtra pelo usuário; transação de outro usuário equivale a não encontrada.
        shouldBeNotFoundFor(command());
    }

    @Test
    void shouldRejectNonManualSourceWithoutChangingOrSavingTransaction() {
        Transaction transaction = transaction(TransactionSource.OPEN_FINANCE, null);
        assertRejectedWithoutMutation(transaction);
    }

    @Test
    void shouldRejectTransferTransactionWithoutChangingOrSavingTransaction() {
        Transaction transaction = transaction(TransactionSource.MANUAL, UUID.randomUUID());
        assertRejectedWithoutMutation(transaction);
    }

    @Test
    void shouldDeactivateManualTransactionAndReverseItsAccountEffect() {
        DeleteTransactionCommand command = command();
        Transaction transaction = transaction(TransactionSource.MANUAL, null);
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));
        when(financialAccountRepository.findByIdAndUserIdAndStatusForUpdate(
                transaction.getAccountId(), command.userId(), FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.of(account));
        when(account.getType()).thenReturn(FinancialAccountType.BANK);

        useCase.execute(command);

        assertFalse(transaction.isActive());
        verify(account).reverseTransaction(transaction);
        verify(financialAccountRepository).save(account);
        verify(transactionRepository).save(transaction);
        verifyNoInteractions(invoiceRepository);
    }

    @Test
    void shouldAllowDeletingRecurrenceOccurrenceBecauseUseCaseAllowsIt() {
        DeleteTransactionCommand command = command();
        Transaction transaction = transaction(TransactionSource.RECURRENCE, null);
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));
        when(financialAccountRepository.findByIdAndUserIdAndStatusForUpdate(
                transaction.getAccountId(), command.userId(), FinancialAccountStatus.ACTIVE))
                .thenReturn(Optional.of(account));
        when(account.getType()).thenReturn(FinancialAccountType.BANK);

        useCase.execute(command);

        assertFalse(transaction.isActive());
        verify(account).reverseTransaction(transaction);
        verify(transactionRepository).save(transaction);
    }

    private void shouldBeNotFoundFor(DeleteTransactionCommand command) {
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(financialAccountRepository, invoiceRepository);
    }

    private void assertRejectedWithoutMutation(Transaction transaction) {
        DeleteTransactionCommand command = command();
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));

        assertThrows(IllegalStateException.class, () -> useCase.execute(command));

        assertTrue(transaction.isActive());
        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(financialAccountRepository, invoiceRepository);
    }

    private DeleteTransactionCommand command() {
        return new DeleteTransactionCommand(UUID.randomUUID(), UUID.randomUUID());
    }

    private Transaction transaction(TransactionSource source, UUID transferId) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setUserId(UUID.randomUUID());
        transaction.setAccountId(UUID.randomUUID());
        transaction.setCategoryId(UUID.randomUUID());
        transaction.setAmount(new BigDecimal("45.90"));
        transaction.setType(TransactionType.EXPENSE);
        transaction.setPurpose(TransactionPurpose.STANDARD);
        transaction.setSource(source);
        transaction.setTransferId(transferId);
        transaction.setDescription("Transação original");
        return transaction;
    }
}
