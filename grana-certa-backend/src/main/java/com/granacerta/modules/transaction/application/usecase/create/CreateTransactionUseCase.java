package com.granacerta.modules.transaction.application.usecase.create;

import com.granacerta.modules.transaction.domain.exception.InvalidIdempotencyKeyException;
import com.granacerta.modules.transaction.domain.exception.IdempotencyConflictException;
import com.granacerta.modules.transaction.domain.exception.TransactionIntegrityException;
import com.granacerta.modules.transaction.domain.exception.UnsupportedTransactionAccountException;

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
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;


@Transactional
@Slf4j
public class CreateTransactionUseCase {

    private final FinancialAccountRepository financialAccountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final InvoiceResolver invoiceResolver;
    private final InvoiceRepository invoiceRepository;

    public CreateTransactionUseCase(FinancialAccountRepository financialAccountRepository, CategoryRepository categoryRepository, TransactionRepository transactionRepository, InvoiceResolver invoiceResolver, InvoiceRepository invoiceRepository) {
        this.financialAccountRepository = financialAccountRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.invoiceResolver = invoiceResolver;
        this.invoiceRepository = invoiceRepository;
    }


    @Transactional
    public CreateTransactionResult execute(CreateTransactionCommand command) {


        FinancialAccount account = lockAccount(command);


        var existingTransaction = checkIdempotency(account, command);

        if (existingTransaction.isPresent()) {
            return buildResult(existingTransaction.get());
        }

        validateTransactionTypeForAccount(account, command.type());
        if (command.categoryId() != null) {
            validateCategory(command);
        }

        Transaction transaction = createTransaction(account, command);
        finalizeTransactionSetup(transaction, account,command);


        applyAccountOrInvoiceEffects(account, transaction);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return buildResult(savedTransaction);
    }


    private boolean isCreditAccount(FinancialAccount account) {
        return FinancialAccountType.CREDIT.equals(account.getType());
    }

    private boolean isCreditExpense(FinancialAccount account, TransactionType type) {
        return isCreditAccount(account) && type == TransactionType.EXPENSE;
    }

    private FinancialAccount lockAccount(CreateTransactionCommand command) {
        return financialAccountRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        command.accountId(),
                        command.userId(),
                        FinancialAccountStatus.ACTIVE
                )
                .orElseThrow(() -> new FinancialAccountNotFoundException("Account not found"));
    }

    private Optional<Transaction> checkIdempotency(
            FinancialAccount account,
            CreateTransactionCommand command
    ) {
        if (command.recurrenceId() != null) {
            return Optional.empty();
        }

        if (command.idempotencyKey() == null) {
            if (isCreditExpense(account, command.type())) {
                throw new InvalidIdempotencyKeyException(
                        "Idempotency key is required for credit card purchases"
                );
            }

            return Optional.empty();
        }

        var existing = transactionRepository.findByAccountIdAndIdempotencyKey(
                account.getId(),
                command.idempotencyKey()
        );

        if (existing.isPresent() && !matchesCommand(existing.get(), command)) {
            throw new IdempotencyConflictException(
                    "Idempotency key was already used for a different transaction"
            );
        }

        return existing;
    }

    private void finalizeTransactionSetup(Transaction transaction, FinancialAccount account, CreateTransactionCommand command) {
        transaction.setIdempotencyKey(command.idempotencyKey());
        if (transaction.isCreditCardExpense(account,transaction)) {
            if (transaction.getInvoiceId() == null) {
                throw new TransactionIntegrityException("Credit card purchase must be associated with an invoice");
            }
        }
    }

    private void applyAccountOrInvoiceEffects(
            FinancialAccount account,
            Transaction transaction
    ) {
        if (transaction.getStatus() != TransactionStatus.POSTED) {
            return;
        }

        if (isCreditAccount(account)
                && transaction.getType() == TransactionType.EXPENSE) {

            Invoice invoice = invoiceRepository
                    .findByIdForUpdate(transaction.getInvoiceId())
                    .orElseThrow(() ->
                            new TransactionIntegrityException("Invoice not found")
                    );

            invoice.addPurchaseAmount(transaction.getAmount());

            account.consumeCreditLimit(transaction.getAmount());

            invoiceRepository.save(invoice);
            financialAccountRepository.save(account);

            return;
        }

        account.applyTransaction(transaction);
        financialAccountRepository.save(account);
    }

    private Transaction createTransaction(FinancialAccount account, CreateTransactionCommand command) {
        if (isCreditAccount(account)) {
            return createCreditCardTransaction(account, command);
        }

        if (command.recurrenceId() != null) {
            return Transaction.createRecurrenceTransaction(
                    command.userId(),
                    command.accountId(),
                    command.categoryId(),
                    command.type(),
                    command.amount(),
                    command.transactionDate(),
                    command.description(),
                    command.recurrenceId(),
                    command.recurrenceOccurrenceDate()
            );
        }

        return Transaction.createManualTransaction(command);
    }

    private Transaction createCreditCardTransaction(FinancialAccount account, CreateTransactionCommand command) {
        Invoice invoice = invoiceResolver.resolve(account, command.transactionDate());

        return Transaction.createInvoiceTransaction(
                command.userId(),
                command.accountId(),
                command.categoryId(),
                command.type(),
                command.amount(),
                command.transactionDate(),
                command.description(),
                invoice.getId(),
                command.recurrenceId(),
                command.recurrenceOccurrenceDate()
        );
    }

    private void validateCategory(CreateTransactionCommand command) {
        categoryRepository
                .findAvailableCategoryById(
                        command.categoryId(),
                        command.userId()
                )
                .orElseThrow(() -> new CategoryNotFoundException("Category not found"));
    }

    private void validateTransactionTypeForAccount(FinancialAccount account, TransactionType transactionType) {
        if (isCreditAccount(account) && transactionType != TransactionType.EXPENSE) {
            throw new UnsupportedTransactionAccountException("Credit accounts only support expense transactions");
        }
    }

    private boolean matchesCommand(Transaction transaction, CreateTransactionCommand command) {
        return transaction.getSource() == TransactionSource.MANUAL
                && Objects.equals(transaction.getAccountId(), command.accountId())
                && Objects.equals(transaction.getUserId(), command.userId())
                && Objects.equals(transaction.getCategoryId(), command.categoryId())
                && transaction.getType() == command.type()
                && transaction.getAmount() != null && command.amount() != null
                && transaction.getAmount().compareTo(command.amount()) == 0
                && Objects.equals(transaction.getTransactionDate(), command.transactionDate())
                && Objects.equals(transaction.getDescription(), command.description())
                && Objects.equals(transaction.getStatus(), command.status());
    }

    private CreateTransactionResult buildResult(Transaction transaction) {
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
