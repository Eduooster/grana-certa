package com.granacerta.modules.recurrence.application.usecase.create;

import com.granacerta.modules.category.domain.exception.CategoryNotFoundException;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceCreationMode;
import com.granacerta.modules.recurrence.domain.exception.InvalidRecurrenceConfigurationException;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.transaction.domain.exception.IdempotencyConflictException;
import com.granacerta.modules.transaction.domain.exception.InvalidIdempotencyKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Slf4j
public class CreateRecurrenceUseCase {


    private final FinancialAccountRepository financialAccountRepository;
    private final CategoryRepository categoryRepository;


    private final RecurrenceRepository recurrenceRepository;

    public CreateRecurrenceUseCase(FinancialAccountRepository financialAccountRepository, CategoryRepository categoryRepository, RecurrenceRepository recurrenceRepository) {
        this.financialAccountRepository = financialAccountRepository;
        this.categoryRepository = categoryRepository;

        this.recurrenceRepository = recurrenceRepository;
    }

    @Transactional
    public CreateRecurrenceResult execute(CreateRecurrenceCommand command) {
        Objects.requireNonNull(command, "Command is required");
        if (command.idempotencyKey() == null) {
            throw new InvalidIdempotencyKeyException("Idempotency key is required for recurrences");
        }
        if (command.creationMode() == null) {
            throw new InvalidRecurrenceConfigurationException("Recurrence creation mode is required");
        }

        // Replays must work even after the rule, account or category has been deactivated.
        var existing = recurrenceRepository.findByUserIdAndIdempotencyKey(
                command.userId(), command.idempotencyKey());
        if (existing.isPresent()) {
            return replay(existing.get(), command);
        }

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

        // Same-account requests serialize with each other and with the transaction orchestrator.
        // The unique database constraint covers competing requests on different accounts.
        existing = recurrenceRepository.findByUserIdAndIdempotencyKey(
                command.userId(), command.idempotencyKey());
        if (existing.isPresent()) {
            return replay(existing.get(), command);
        }

        if (account.getType() == FinancialAccountType.CREDIT) {
            throw new InvalidRecurrenceConfigurationException(
                    "Credit account recurrences are not supported"
            );
        }

        if (command.categoryId() != null) {
            categoryRepository
                    .findAvailableCategoryById(
                            command.categoryId(),
                            command.userId()
                    )
                    .orElseThrow(() ->
                            new CategoryNotFoundException(
                                    "Category not found"
                            )
                    );
        }


        Recurrence recurrence = Recurrence.create(command);

        Recurrence savedRecurrence = recurrenceRepository.save(recurrence);

        return toResult(savedRecurrence);
    }

    private CreateRecurrenceResult replay(Recurrence recurrence, CreateRecurrenceCommand command) {
        // A combined operation can only replay through its existing initial transaction.
        // Reusing a rule here would let the orchestrator post another initial transaction.
        if (command.creationMode() == RecurrenceCreationMode.WITH_INITIAL_TRANSACTION
                || recurrence.getCreationMode() != command.creationMode()) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for another recurrence operation");
        }

        boolean matches = Objects.equals(recurrence.getUserId(), command.userId())
                && Objects.equals(recurrence.getAccountId(), command.accountId())
                && Objects.equals(recurrence.getCategoryId(), command.categoryId())
                && recurrence.getType() == command.type()
                && recurrence.getAmount() != null && command.amount() != null
                && recurrence.getAmount().compareTo(command.amount()) == 0
                && Objects.equals(recurrence.getDescription(), command.description())
                && recurrence.getFrequency() == command.frequency()
                && Objects.equals(recurrence.getIntervalValue(), command.interval())
                && Objects.equals(recurrence.getStartDate(), command.startDate())
                && Objects.equals(recurrence.getEndDate(), command.endDate());

        if (!matches) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for different recurrence data");
        }
        return toResult(recurrence);
    }

    private CreateRecurrenceResult toResult(Recurrence recurrence) {
        return new CreateRecurrenceResult(
                recurrence.getId(),
                recurrence.getUserId(),
                recurrence.getAccountId(),
                recurrence.getCategoryId(),
                recurrence.getType(),
                recurrence.getAmount(),
                recurrence.getStartDate(),
                recurrence.getEndDate(),
                recurrence.getFrequency(),
                recurrence.getIntervalValue(),
                recurrence.getDescription(),
                recurrence.getStatus(),
                recurrence.getCreatedAt(),
                recurrence.getIdempotencyKey()
        );
    }
}
