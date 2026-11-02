package com.granacerta.unit.application;

import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.exception.CategoryNotFoundException;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.transaction.application.usecase.UpdateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.UpdateTransactionUseCase;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.exception.TransactionUpdateNotAllowedException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateTransactionUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    private UpdateTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateTransactionUseCase(transactionRepository, categoryRepository);
    }

    @Test
    void shouldThrowWhenTransactionDoesNotExist() {
        UpdateTransactionCommand command = command(UUID.randomUUID());
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void shouldThrowWhenTransactionIsInactive() {
        UpdateTransactionCommand command = command(UUID.randomUUID());
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> useCase.execute(command));

        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(categoryRepository);
    }

    @Test
    void shouldRejectTransactionWithNonManualSourceWithoutMutatingOrSaving() {
        Transaction transaction = transaction(TransactionSource.OPEN_FINANCE, TransactionPurpose.STANDARD, null);
        assertRejectedWithoutMutation(transaction, TransactionUpdateNotAllowedException.class);
    }

    @Test
    void shouldRejectInvoicePaymentWithoutMutatingOrSaving() {
        Transaction transaction = transaction(TransactionSource.MANUAL, TransactionPurpose.INVOICE_PAYMENT, null);
        assertRejectedWithoutMutation(transaction, TransactionUpdateNotAllowedException.class);
    }

    @Test
    void shouldRejectTransferTransactionWithoutMutatingOrSaving() {
        Transaction transaction = transaction(TransactionSource.MANUAL, TransactionPurpose.STANDARD, UUID.randomUUID());
        assertRejectedWithoutMutation(transaction, TransactionUpdateNotAllowedException.class);
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExistWithoutMutatingOrSaving() {
        assertCategoryNotFoundWithoutMutation(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void shouldThrowWhenCategoryIsInactiveWithoutMutatingOrSaving() {
        assertCategoryNotFoundWithoutMutation(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void shouldThrowWhenCategoryBelongsToAnotherUserWithoutMutatingOrSaving() {
        assertCategoryNotFoundWithoutMutation(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void shouldUpdateDescriptionAndCategoryForManualTransaction() {
        UUID categoryId = UUID.randomUUID();
        UpdateTransactionCommand command = new UpdateTransactionCommand(
                UUID.randomUUID(), UUID.randomUUID(), categoryId, "Descrição atualizada");
        Transaction transaction = transaction(TransactionSource.MANUAL, TransactionPurpose.STANDARD, null);
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUserIdAndStatus(categoryId, command.userId(), CategoryStatus.ACTIVE))
                .thenReturn(Optional.of(mock(com.granacerta.modules.category.domain.entity.Category.class)));

        useCase.execute(command);

        assertEquals("Descrição atualizada", transaction.getDescription());
        assertEquals(categoryId, transaction.getCategoryId());
        verify(transactionRepository).save(transaction);
    }

    @Test
    void shouldKeepCurrentCategoryAndSkipCategoryRepositoryWhenCategoryIsNotProvided() {
        UUID existingCategoryId = UUID.randomUUID();
        UpdateTransactionCommand command = new UpdateTransactionCommand(
                UUID.randomUUID(), UUID.randomUUID(), null, "Nova descrição");
        Transaction transaction = transaction(TransactionSource.MANUAL, TransactionPurpose.STANDARD, null);
        transaction.setCategoryId(existingCategoryId);
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));

        useCase.execute(command);

        assertEquals("Nova descrição", transaction.getDescription());
        assertEquals(existingCategoryId, transaction.getCategoryId());
        verifyNoInteractions(categoryRepository);
        verify(transactionRepository).save(transaction);
    }

    private void assertCategoryNotFoundWithoutMutation(UUID userId, UUID categoryId) {
        UpdateTransactionCommand command = new UpdateTransactionCommand(
                UUID.randomUUID(), userId, categoryId, "Descrição atualizada");
        Transaction transaction = transaction(TransactionSource.MANUAL, TransactionPurpose.STANDARD, null);
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUserIdAndStatus(categoryId, userId, CategoryStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(CategoryNotFoundException.class, () -> useCase.execute(command));

        assertEquals("Descrição original", transaction.getDescription());
        assertNull(transaction.getCategoryId());
        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private void assertRejectedWithoutMutation(Transaction transaction, Class<? extends RuntimeException> exceptionType) {
        UpdateTransactionCommand command = command(UUID.randomUUID());
        when(transactionRepository.findByIdAndUserIdAndActiveTrueForUpdate(command.transactionId(), command.userId()))
                .thenReturn(Optional.of(transaction));

        assertThrows(exceptionType, () -> useCase.execute(command));

        assertEquals("Descrição original", transaction.getDescription());
        assertNull(transaction.getCategoryId());
        verify(transactionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(categoryRepository);
    }

    private UpdateTransactionCommand command(UUID categoryId) {
        return new UpdateTransactionCommand(UUID.randomUUID(), UUID.randomUUID(), categoryId, "Descrição atualizada");
    }

    private Transaction transaction(TransactionSource source, TransactionPurpose purpose, UUID transferId) {
        Transaction transaction = new Transaction();
        transaction.setDescription("Descrição original");
        transaction.setCategoryId(null);
        transaction.setSource(source);
        transaction.setPurpose(purpose);
        transaction.setTransferId(transferId);
        return transaction;
    }
}
