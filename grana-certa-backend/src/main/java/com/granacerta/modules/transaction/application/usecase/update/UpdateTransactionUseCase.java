package com.granacerta.modules.transaction.application.usecase.update;

import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.exception.CategoryNotFoundException;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.exception.TransactionUpdateNotAllowedException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public void execute(UpdateTransactionCommand command) {

        Transaction transaction = transactionRepository
                .findByIdAndUserIdAndActiveTrueForUpdate(
                        command.transactionId(),
                        command.userId()
                )
                .orElseThrow(() ->
                        new TransactionNotFoundException("Transaction not found")
                );

        if (transaction.getSource() != TransactionSource.MANUAL) {
            throw new TransactionUpdateNotAllowedException(
                    "Transaction source not allowed"
            );
        }

        if (transaction.getPurpose() == TransactionPurpose.INVOICE_PAYMENT) {
            throw new TransactionUpdateNotAllowedException(
                    "Invoice payment transactions cannot be updated"
            );
        }

        if (transaction.getTransferId() != null) {
            throw new TransactionUpdateNotAllowedException(
                    "Transfer transactions cannot be updated"
            );
        }

        if (command.categoryId() != null) {
            validateCategory(command);
        }

        transaction.update(command);

        transactionRepository.save(transaction);
    }

    private void validateCategory(
            UpdateTransactionCommand command
    ) {
        categoryRepository
                .findByIdAndUserIdAndStatus(
                        command.categoryId(),
                        command.userId(),
                        CategoryStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new CategoryNotFoundException(
                                "Category not found"
                        )
                );
    }
}