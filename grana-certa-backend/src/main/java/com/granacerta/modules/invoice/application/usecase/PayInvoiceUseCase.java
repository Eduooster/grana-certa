package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.exception.InvalidInvoicePaymentException;
import com.granacerta.modules.invoice.domain.exception.InvoiceNotFoundException;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

public class PayInvoiceUseCase {

        private final InvoiceRepository invoiceRepository;
        private final FinancialAccountRepository financialAccountRepository;
        private final TransactionRepository transactionRepository;

        public PayInvoiceUseCase(
                InvoiceRepository invoiceRepository,
                FinancialAccountRepository financialAccountRepository,
                TransactionRepository transactionRepository
        ) {
            this.invoiceRepository = invoiceRepository;
            this.financialAccountRepository = financialAccountRepository;
            this.transactionRepository = transactionRepository;
        }

        @Transactional
        public void execute(PayInvoiceCommand command) {


            UUID creditAccountId = invoiceRepository
                    .findAccountIdByInvoiceIdAndUserId(
                            command.invoiceId(),
                            command.userId()
                    )
                    .orElseThrow(() ->
                            new InvoiceNotFoundException("Invoice not found")
                    );

            UUID sourceAccountId = command.sourceAccountId();

            if (creditAccountId.equals(sourceAccountId)) {
                throw new InvalidInvoicePaymentException(
                        "Credit account cannot pay its own invoice"
                );
            }


            UUID firstId = creditAccountId.compareTo(sourceAccountId) < 0
                    ? creditAccountId
                    : sourceAccountId;

            UUID secondId = creditAccountId.compareTo(sourceAccountId) < 0
                    ? sourceAccountId
                    : creditAccountId;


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

            FinancialAccount creditAccount =
                    creditAccountId.equals(firstAccount.getId())
                            ? firstAccount
                            : secondAccount;

            FinancialAccount sourceAccount =
                    sourceAccountId.equals(firstAccount.getId())
                            ? firstAccount
                            : secondAccount;


            if (creditAccount.getType() != FinancialAccountType.CREDIT) {
                throw new InvalidInvoicePaymentException(
                        "Invoice account must be a credit card"
                );
            }

            if (sourceAccount.getStatus() != FinancialAccountStatus.ACTIVE) {
                throw new InvalidInvoicePaymentException(
                        "Source account must be active"
                );
            }


            Invoice invoice = invoiceRepository
                    .findByIdAndAccountUserIdForUpdate(
                            command.invoiceId(),
                            command.userId()
                    )
                    .orElseThrow(() ->
                            new InvoiceNotFoundException("Invoice not found")
                    );

            if (!invoice.getAccountId().equals(creditAccount.getId())) {
                throw new IllegalStateException(
                        "Invoice account does not match credit account"
                );
            }


            invoice.pay(sourceAccount);


            creditAccount.restoreCreditLimit(invoice.getTotalAmount());


            Transaction paymentTransaction =
                    Transaction.createInvoicePayment(
                            sourceAccount,
                            invoice,
                            LocalDate.now()
                    );


            transactionRepository.save(paymentTransaction);
            invoiceRepository.save(invoice);
            financialAccountRepository.save(sourceAccount);
            financialAccountRepository.save(creditAccount);
        }
    }
