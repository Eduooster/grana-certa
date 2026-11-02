package com.granacerta.modules.transaction.application.usecase.confirm;

import com.granacerta.modules.transaction.domain.exception.TransactionOperationNotAllowedException;
import com.granacerta.modules.transaction.domain.exception.TransactionIntegrityException;
import com.granacerta.modules.transaction.domain.exception.UnsupportedTransactionAccountException;


import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

public class ConfirmPendingTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository financialAccountRepository;

    public ConfirmPendingTransactionUseCase(TransactionRepository transactionRepository, FinancialAccountRepository financialAccountRepository) {
        this.transactionRepository = transactionRepository;
        this.financialAccountRepository = financialAccountRepository;
    }

    @Transactional
    public ConfirmPendingTransactionResult execute(
            ConfirmPendingTransactionCommand command
    ) {

        Transaction reference = transactionRepository
                .findByIdAndUserIdAndActiveTrue(
                        command.transactionId(),
                        command.userId()
                )
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found"
                        )
                );


        FinancialAccount account = financialAccountRepository
                .findByIdAndUserIdForUpdate(
                        reference.getAccountId(),
                        command.userId()
                )
                .orElseThrow(() ->
                        new FinancialAccountNotFoundException(
                                "Account not found"
                        )
                );


        Transaction transaction = transactionRepository
                .findByIdAndUserIdAndActiveTrueForUpdate(
                        command.transactionId(),
                        command.userId()
                )
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found"
                        )
                );

        if (!transaction.getAccountId().equals(account.getId())) {
            throw new TransactionIntegrityException(
                    "Transaction account changed during confirmation"
            );
        }

        if (transaction.getSource() != TransactionSource.RECURRENCE) {
            throw new TransactionOperationNotAllowedException(
                    "Only recurrence transactions can be confirmed"
            );
        }

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new TransactionOperationNotAllowedException(
                    "Only pending transactions can be confirmed"
            );
        }

        if (account.getStatus() != FinancialAccountStatus.ACTIVE) {
            throw new TransactionOperationNotAllowedException(
                    "Account must be active"
            );
        }

        if (account.getType() == FinancialAccountType.CREDIT) {
            throw new UnsupportedTransactionAccountException(
                    "Credit account transactions require invoice processing"
            );
        }

        transaction.markAsPosted();
        account.applyTransaction(transaction);

        financialAccountRepository.save(account);
        transactionRepository.save(transaction);

        return new ConfirmPendingTransactionResult(
                transaction.getId(),
                transaction.getStatus()
        );
    }
}
