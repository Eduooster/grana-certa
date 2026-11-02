package com.granacerta.modules.financialConnection.application.usecase.Imports;


import com.granacerta.modules.category.application.usecase.ResolveTransactionCategoryUseCase;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialConnection.application.gateway.ExternalTransaction;
import com.granacerta.modules.financialConnection.application.gateway.FinancialTransactionProviderGateway;
import com.granacerta.modules.financialConnection.domain.entity.FinancialConnection;
import com.granacerta.modules.financialConnection.domain.exception.FinancialConnectionNotFoundException;
import com.granacerta.modules.financialConnection.domain.repository.FinancialConnectionRepository;
import com.granacerta.modules.invoice.domain.entity.Invoice;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.domain.entity.Transaction;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
public class ImportTransactionsUseCase {

    private final FinancialConnectionRepository financialConnectionRepository;
    private final FinancialTransactionProviderGateway financialTransactionProviderGateway;
    private final FinancialAccountRepository financialAccountRepository;
    private final ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase;
    private final TransactionRepository transactionRepository;
    private final InvoiceRepository invoiceRepository;

    public ImportTransactionsUseCase(FinancialConnectionRepository financialConnectionRepository, FinancialTransactionProviderGateway financialTransactionProviderGateway, FinancialAccountRepository financialAccountRepository, ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase, TransactionRepository transactionRepository, InvoiceRepository invoiceRepository) {
        this.financialConnectionRepository = financialConnectionRepository;
        this.financialTransactionProviderGateway = financialTransactionProviderGateway;
        this.financialAccountRepository = financialAccountRepository;
        this.resolveTransactionCategoryUseCase = resolveTransactionCategoryUseCase;
        this.transactionRepository = transactionRepository;
        this.invoiceRepository = invoiceRepository;
    }


    @Transactional
    public void execute(String connectionId) {

        FinancialConnection connection =
                financialConnectionRepository
                        .findByExternalId(connectionId)
                        .orElseThrow(() ->
                                new FinancialConnectionNotFoundException(
                                        "Financial Connection not found for item: "
                                                + connectionId
                                )
                        );

        List<FinancialAccount> accounts =
                financialAccountRepository.findAllByConnectionId(
                        connection.getId()
                );

        for (FinancialAccount account : accounts) {



            List<ExternalTransaction> externalTransactions =
                    financialTransactionProviderGateway
                            .fetchTransactions(account.getExternalId());


            for (ExternalTransaction externalTransaction : externalTransactions) {



                var existingTransaction = transactionRepository
                        .findByExternalId(externalTransaction.externalId());
                if (existingTransaction.isPresent()) {
                    Transaction transaction = existingTransaction.get();
                    if (transaction.getInvoiceId() == null && externalTransaction.externalInvoiceId() != null) {
                        UUID resolvedInvoiceId = resolveInvoiceId(externalTransaction, account);
                        if (resolvedInvoiceId != null && account.getId().equals(transaction.getAccountId())) {
                            transaction.setInvoiceId(resolvedInvoiceId);
                            log.info("Backfilling invoice link for transaction externalId={} invoiceId={}",
                                    externalTransaction.externalId(), resolvedInvoiceId);
                            transactionRepository.save(transaction);
                        }
                    }
                    continue;
                }

                UUID categoryId = resolveTransactionCategoryUseCase
                        .execute(externalTransaction.description())
                        .orElse(null);
                UUID invoiceId = resolveInvoiceId(externalTransaction, account);

                Transaction transaction =
                        Transaction.createFromProvider(
                                connection.getUserId(),
                                account.getId(),
                                externalTransaction.externalId(),
                                externalTransaction.type(),
                                externalTransaction.amount(),
                                externalTransaction.transactionDate(),
                                externalTransaction.description(),
                                categoryId,invoiceId,externalTransaction
                                        .transactionStatus()
                        );

                log.info("Saving provider transaction externalId={} externalInvoiceId={} resolvedInvoiceId={}",
                        externalTransaction.externalId(), externalTransaction.externalInvoiceId(), transaction.getInvoiceId());
                transactionRepository.save(transaction);


            }


        }



    }

    private UUID resolveInvoiceId(ExternalTransaction externalTransaction, FinancialAccount account) {
        if (externalTransaction.externalInvoiceId() == null) {
            return null;
        }

        UUID invoiceId = invoiceRepository.findByExternalIdAndAccountId(
                externalTransaction.externalInvoiceId(), account.getId())
                .map(Invoice::getId)
                .orElse(null);

        if (invoiceId == null) {
            log.warn("Invoice not found for provider transaction externalId={} externalInvoiceId={} accountId={}",
                    externalTransaction.externalId(), externalTransaction.externalInvoiceId(), account.getId());
        } else {
            log.debug("Resolved provider invoice externalInvoiceId={} to internal invoiceId={} accountId={}",
                    externalTransaction.externalInvoiceId(), invoiceId, account.getId());
        }
        return invoiceId;
    }
}
