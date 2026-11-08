package com.granacerta.modules.transaction.application.usecase.delete;

import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.exception.TransactionOperationNotAllowedException;
import com.granacerta.modules.transaction.domain.exception.TransactionIntegrityException;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionSource;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import com.granacerta.modules.transaction.domain.exception.TransactionNotFoundException;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;


public class DeleteTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository financialAccountRepository;
    private final InvoiceRepository invoiceRepository;

    public DeleteTransactionUseCase(TransactionRepository transactionRepository, FinancialAccountRepository financialAccountRepository, InvoiceRepository invoiceRepository) {
        this.transactionRepository = transactionRepository;
        this.financialAccountRepository = financialAccountRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
    public void execute(DeleteTransactionCommand command) {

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

        validateTransactionCanBeDeleted(transaction);

        if (transaction.getStatus() == TransactionStatus.POSTED) {

            FinancialAccount account = financialAccountRepository
                    .findByIdAndUserIdAndStatusForUpdate(
                            transaction.getAccountId(),
                            command.userId(),
                            FinancialAccountStatus.ACTIVE
                    )
                    .orElseThrow(() ->
                            new FinancialAccountNotFoundException(
                                    "Financial account not found"
                            )
                    );

            if (isCreditCardExpense(account, transaction)) {
                reverseCreditCardExpense(account, transaction);
            } else {
                account.reverseTransaction(transaction);
                financialAccountRepository.save(account);
            }
        }

        transaction.deactivate();
        transactionRepository.save(transaction);
    }

    private void validateTransactionCanBeDeleted(Transaction transaction) {

        if (transaction.getPurpose() == TransactionPurpose.INVOICE_PAYMENT) {
            throw new TransactionOperationNotAllowedException(
                    "Invoice payment transactions cannot be deleted"
            );
        }

        if (transaction.getTransferId() != null) {
            throw new TransactionOperationNotAllowedException(
                    "Transfer transactions must be reversed through the transfer flow"
            );
        }

        if (transaction.getSource() == TransactionSource.RECURRENCE) {
            // Excluir a ocorrência não desativa a recorrência.
            return;
        }

        if (transaction.getSource() != TransactionSource.MANUAL) {
            throw new TransactionOperationNotAllowedException(
                    "This transaction source cannot be deleted through this operation"
            );
        }
    }

    private boolean isCreditCardExpense(
            FinancialAccount account,
            Transaction transaction
    ) {
        return account.getType() == FinancialAccountType.CREDIT
                && transaction.getType() == TransactionType.EXPENSE;
    }

    private void reverseCreditCardExpense(
            FinancialAccount account,
            Transaction transaction
    ) {
        if (transaction.getInvoiceId() == null) {
            throw new TransactionIntegrityException(
                    "Credit card transaction must be associated with an invoice"
            );
        }

        Invoice invoice = invoiceRepository
                .findByIdForUpdate(transaction.getInvoiceId())
                .orElseThrow(() ->
                            new TransactionIntegrityException("Invoice not found")
                );

        invoice.removePurchaseAmount(transaction.getAmount());
        account.restoreCreditLimit(transaction.getAmount());

        invoiceRepository.save(invoice);
        financialAccountRepository.save(account);
    }
}
