package com.granacerta.modules.transfer.application.usecase;


import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transfer.domain.entity.Transfer;
import com.granacerta.modules.transfer.domain.exception.InvalidTransferException;
import com.granacerta.modules.transfer.domain.exception.TransferNotFoundException;
import com.granacerta.modules.transfer.domain.repository.TransferRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class DeleteTransferUseCase {

    private final TransferRepository transferRepository;
    private final FinancialAccountRepository financialAccountRepository;
    private final TransactionRepository transactionRepository;

    public DeleteTransferUseCase(
            TransferRepository transferRepository,
            FinancialAccountRepository financialAccountRepository,
            TransactionRepository transactionRepository
    ) {
        this.transferRepository = transferRepository;
        this.financialAccountRepository = financialAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void execute(DeleteTransferCommand command) {


        Transfer transfer = transferRepository
                .findByIdAndUserIdAndActiveTrueForUpdate(
                        command.transferId(),
                        command.userId()
                )
                .orElseThrow(() ->
                        new TransferNotFoundException("Transfer not found")
                );

        UUID sourceId = transfer.getSourceAccountId();
        UUID destinationId = transfer.getDestinationAccountId();

        if (sourceId.equals(destinationId)) {
            throw new InvalidTransferException(
                    "Source and destination accounts must be different"
            );
        }

        // 2. Define a ordem de bloqueio das contas
        UUID firstId = sourceId.compareTo(destinationId) < 0
                ? sourceId
                : destinationId;

        UUID secondId = sourceId.compareTo(destinationId) < 0
                ? destinationId
                : sourceId;

        // 3. Bloqueia ambas as contas
        FinancialAccount firstAccount = financialAccountRepository
                .findByIdAndUserIdForUpdate(firstId, command.userId())
                .orElseThrow(() ->
                        new FinancialAccountNotFoundException(
                                "Financial account not found"
                        )
                );

        FinancialAccount secondAccount = financialAccountRepository
                .findByIdAndUserIdForUpdate(secondId, command.userId())
                .orElseThrow(() ->
                        new FinancialAccountNotFoundException(
                                "Financial account not found"
                        )
                );

        FinancialAccount sourceAccount = sourceId.equals(firstId)
                ? firstAccount
                : secondAccount;

        FinancialAccount destinationAccount = destinationId.equals(firstId)
                ? firstAccount
                : secondAccount;


        if (!sourceAccount.supportsTransfer()
                || !destinationAccount.supportsTransfer()) {
            throw new InvalidTransferException(
                    "Transfer reversal is not supported for these accounts"
            );
        }


        List<Transaction> transactions = transactionRepository
                .findActiveByTransferIdAndUserIdForUpdate(
                        transfer.getId(),
                        command.userId()
                );

        if (transactions.size() != 2) {
            throw new InvalidTransferException(
                    "Transfer must have exactly two active transactions"
            );
        }

        Transaction expense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE
                        && sourceId.equals(t.getAccountId()))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidTransferException(
                                "Transfer expense transaction not found"
                        )
                );

        Transaction income = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME
                        && destinationId.equals(t.getAccountId()))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidTransferException(
                                "Transfer income transaction not found"
                        )
                );


        if (expense.getAmount().compareTo(transfer.getAmount()) != 0
                || income.getAmount().compareTo(transfer.getAmount()) != 0) {
            throw new InvalidTransferException(
                    "Transfer amount does not match its transactions"
            );
        }


        destinationAccount.applyDebit(transfer.getAmount());
        sourceAccount.applyCredit(transfer.getAmount());


        expense.deactivate();
        income.deactivate();
        transfer.deactivate();


        financialAccountRepository.save(sourceAccount);
        financialAccountRepository.save(destinationAccount);

        transactionRepository.save(expense);
        transactionRepository.save(income);

        transferRepository.save(transfer);
    }
}

