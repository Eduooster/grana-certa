package com.granacerta.modules.transaction.orchestrator;

import com.granacerta.modules.transaction.domain.exception.TransactionIntegrityException;
import com.granacerta.modules.transaction.domain.exception.MissingRecurrenceDataException;
import com.granacerta.modules.transaction.domain.exception.InvalidIdempotencyKeyException;
import com.granacerta.modules.transaction.domain.exception.InvalidRecurrenceOccurrenceException;
import com.granacerta.modules.transaction.domain.exception.IdempotencyConflictException;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.recurrence.RecurrenceData;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceResult;
import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceUseCase;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceCreationMode;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionCommand;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionResult;
import com.granacerta.modules.transaction.application.usecase.create.CreateTransactionUseCase;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
public class CreateTransactionOrchestrator {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final CreateRecurrenceUseCase createRecurrenceUseCase;

    private final RecurrenceRepository recurrenceRepository;//vvericicar se mantem aqui
    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository financialAccountRepository;

    public CreateTransactionOrchestrator(
            CreateTransactionUseCase createTransactionUseCase,
            CreateRecurrenceUseCase createRecurrenceUseCase, RecurrenceRepository recurrenceRepository, TransactionRepository transactionRepository, FinancialAccountRepository financialAccountRepository
    ) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.createRecurrenceUseCase = createRecurrenceUseCase;
        this.recurrenceRepository = recurrenceRepository;
        this.transactionRepository = transactionRepository;
        this.financialAccountRepository = financialAccountRepository;
    }


    @Transactional
    public CreateTransactionResult execute(
            CreateTransactionOperationCommand command
    ) {
        if (command.recurrence() == null) {
            return createTransactionUseCase.execute(
                    toTransactionCommand(command, null)
            );
        }

        validateRecurrenceOperation(command);

        FinancialAccount account = financialAccountRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        command.accountId(),
                        command.userId(),
                        FinancialAccountStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new FinancialAccountNotFoundException(
                                "Account not found"
                        )
                );

        Optional<Transaction> existing = transactionRepository
                .findByAccountIdAndIdempotencyKey(
                        account.getId(),
                        command.idempotencyKey()
                );

        if (existing.isPresent()) {
            return handleExistingTransaction(existing.get(), command);
        }

        CreateRecurrenceResult recurrenceResult =
                createRecurrenceUseCase.execute(
                        toRecurrenceCommand(command)
                );

        CreateTransactionResult transactionResult =
                createTransactionUseCase.execute(
                        toTransactionCommand(command, recurrenceResult.id())
                );

        advanceFirstOccurrence(recurrenceResult.id());

        return transactionResult;
    }

    private CreateTransactionCommand toTransactionCommand(
            CreateTransactionOperationCommand command,
            UUID recurrenceId
    ) {
        LocalDate recurrenceOccurrenceDate = command.recurrence() != null
                ? command.recurrence().startDate()
                : null;

        return new CreateTransactionCommand(
                command.userId(),
                command.accountId(),
                command.categoryId(),
                command.type(),
                command.amount(),
                command.transactionDate(),
                command.description(),
                recurrenceId,
                recurrenceOccurrenceDate,
                command.status(),
                command.idempotencyKey()
        );
    }



    private CreateRecurrenceCommand toRecurrenceCommand(
            CreateTransactionOperationCommand command
    ) {
        RecurrenceData recurrence = command.recurrence();

        return new CreateRecurrenceCommand(
                command.userId(),
                command.accountId(),
                command.categoryId(),
                command.type(),
                command.amount(),
                command.description(),
                recurrence.frequency(),
                recurrence.intervalValue(),
                recurrence.startDate(),
                recurrence.endDate(),
                command.idempotencyKey(),
                RecurrenceCreationMode.WITH_INITIAL_TRANSACTION
        );
    }

    private void advanceFirstOccurrence(UUID recurrenceId) {
        Recurrence recurrence = recurrenceRepository
                .findByIdForUpdate(recurrenceId)
                .orElseThrow(() ->
                        new TransactionIntegrityException(
                                "Created recurrence not found"
                        )
                );

        recurrence.advanceOccurrence();

        recurrenceRepository.save(recurrence);
    }

    private void validateRecurrenceOperation(
            CreateTransactionOperationCommand command
    ) {
        RecurrenceData recurrence = command.recurrence();

        if (recurrence == null) {
            throw new MissingRecurrenceDataException(
                    "Recurrence data is required"
            );
        }

        if (command.idempotencyKey() == null) {
            throw new InvalidIdempotencyKeyException(
                    "Idempotency key is required for recurring transactions"
            );
        }

        if (!Objects.equals(
                command.transactionDate(),
                recurrence.startDate()
        )) {
            throw new InvalidRecurrenceOccurrenceException(
                    "Transaction date must match recurrence start date"
            );
        }

        if (command.status() != null
                && command.status() != TransactionStatus.POSTED) {
            throw new InvalidRecurrenceOccurrenceException(
                    "Initial recurring transaction must be POSTED"
            );
        }


    }

    private CreateTransactionResult handleExistingTransaction(
            Transaction transaction,
            CreateTransactionOperationCommand command
    ) {
        if (transaction.getSource() != TransactionSource.RECURRENCE
                || transaction.getRecurrenceId() == null) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for another operation"
            );
        }

        boolean transactionMatches =
                Objects.equals(transaction.getUserId(), command.userId())
                        && Objects.equals(transaction.getAccountId(), command.accountId())
                        && Objects.equals(transaction.getCategoryId(), command.categoryId())
                        && transaction.getType() == command.type()
                        && transaction.getAmount() != null
                        && command.amount() != null
                        && transaction.getAmount().compareTo(command.amount()) == 0
                        && Objects.equals(
                        transaction.getTransactionDate(),
                        command.transactionDate()
                )
                        && Objects.equals(
                        transaction.getDescription(),
                        command.description()
                )
                        && Objects.equals(
                        transaction.getRecurrenceOccurrenceDate(),
                        command.recurrence().startDate()
                );

        if (!transactionMatches) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for different transaction data"
            );
        }

        Recurrence recurrence = recurrenceRepository
                .findByIdForUpdate(transaction.getRecurrenceId())
                .orElseThrow(() ->
                        new TransactionIntegrityException(
                                "Original recurrence not found"
                        )
                );

        RecurrenceData requested = command.recurrence();

        // Legacy recurrences have no key; their existing transaction remains the replay anchor.
        if (recurrence.getIdempotencyKey() != null
                && (!Objects.equals(recurrence.getIdempotencyKey(), command.idempotencyKey())
                || recurrence.getCreationMode() != RecurrenceCreationMode.WITH_INITIAL_TRANSACTION)) {
            throw new IdempotencyConflictException(
                    "Idempotency key belongs to another recurrence operation");
        }

        boolean recurrenceMatches =
                recurrence.getFrequency() == requested.frequency()
                        && Objects.equals(
                        recurrence.getIntervalValue(),
                        requested.intervalValue()
                )
                        && Objects.equals(
                        recurrence.getStartDate(),
                        requested.startDate()
                )
                        && Objects.equals(
                        recurrence.getEndDate(),
                        requested.endDate()
                );

        if (!recurrenceMatches) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for different recurrence data"
            );
        }

        return toResult(transaction);
    }


    private CreateTransactionResult toResult(Transaction transaction) {
        return new CreateTransactionResult(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getAccountId(),
                transaction.getCategoryId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getDescription(),
                transaction.getSource(),
                transaction.getCreatedAt()
        );
    }





}
