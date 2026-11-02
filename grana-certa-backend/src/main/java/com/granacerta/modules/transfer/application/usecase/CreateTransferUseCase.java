package com.granacerta.modules.transfer.application.usecase;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import com.granacerta.modules.transfer.domain.entity.Transfer;
import com.granacerta.modules.transfer.domain.exception.InvalidTransferException;
import com.granacerta.modules.transfer.domain.repository.TransferRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
public class CreateTransferUseCase {


    private final TransferRepository transferRepository;
    private final FinancialAccountRepository financialAccountRepository;
    private final TransactionRepository transactionRepository;

    public CreateTransferUseCase(TransferRepository transferRepository, FinancialAccountRepository financialAccountRepository, TransactionRepository transactionRepository) {
        this.transferRepository = transferRepository;
        this.financialAccountRepository = financialAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public CreateTransferResult execute(CreateTransferCommand command) {

        UUID sourceId = command.sourceAccountId();
        UUID destinationId = command.destinationAccountId();

        UUID firstId = sourceId.compareTo(destinationId) < 0
                ? sourceId
                : destinationId;

        UUID secondId = sourceId.compareTo(destinationId) < 0
                ? destinationId
                : sourceId;

        FinancialAccount firstAccount = financialAccountRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        firstId,
                        command.userId(),
                        FinancialAccountStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new FinancialAccountNotFoundException(
                                "Financial account not found"
                        )
                );

        FinancialAccount secondAccount = financialAccountRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        secondId,
                        command.userId(),
                        FinancialAccountStatus.ACTIVE
                )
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
                    "Transfers are not allowed for credit accounts"
            );
        }


        Transfer transfer = Transfer.create(command);

        Transfer savedTransfer = transferRepository.save(transfer);

        Transaction expense = Transaction.createTransferTransaction(
                command.userId(),
                sourceAccount.getId(),
                savedTransfer.getId(),
                TransactionType.EXPENSE,
                command.amount(),
                savedTransfer.getTransferredAt().toLocalDate(),
                "Transferência para " + destinationAccount.getName()
        );


        Transaction income = Transaction.createTransferTransaction(
                command.userId(),
                destinationAccount.getId(),
                savedTransfer.getId(),
                TransactionType.INCOME,
                command.amount(),
                savedTransfer.getTransferredAt().toLocalDate(),
                "Transferência recebida de " + sourceAccount.getName()
        );

        sourceAccount.applyDebit(command.amount());
        destinationAccount.applyCredit(command.amount());
        financialAccountRepository.save(sourceAccount);
        financialAccountRepository.save(destinationAccount);
        transactionRepository.save(expense);
        transactionRepository.save(income);

        return new CreateTransferResult(
                savedTransfer.getId(),
                savedTransfer.getUserId(),
                savedTransfer.getSourceAccountId(),
                savedTransfer.getDestinationAccountId(),
                savedTransfer.getAmount(),
                savedTransfer.getTransferredAt(),
                savedTransfer.getCreatedAt()
        );
    }


}
