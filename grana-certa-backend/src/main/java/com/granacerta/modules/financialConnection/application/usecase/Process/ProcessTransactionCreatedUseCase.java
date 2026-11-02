package com.granacerta.modules.financialConnection.application.usecase.Process;

import com.granacerta.modules.category.application.usecase.ResolveTransactionCategoryUseCase;
import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.exception.FinancialAccountNotFoundException;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialConnection.application.gateway.ExternalTransaction;
import com.granacerta.modules.financialConnection.application.gateway.FinancialTransactionProviderGateway;
import com.granacerta.modules.financialConnection.application.usecase.ProcessTransactionCreatedCommand;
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

public class ProcessTransactionCreatedUseCase {

    private final FinancialConnectionRepository financialConnectionRepository;
    private final FinancialTransactionProviderGateway transactionProvider;
    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository financialAccountRepository;
    private final InvoiceRepository invoiceRepository;
    private final ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase;

    public ProcessTransactionCreatedUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialTransactionProviderGateway transactionProvider,
            TransactionRepository transactionRepository, FinancialAccountRepository financialAccountRepository, InvoiceRepository invoiceRepository, ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase
    ) {
        this.financialConnectionRepository = financialConnectionRepository;
        this.transactionProvider = transactionProvider;
        this.transactionRepository = transactionRepository;
        this.financialAccountRepository = financialAccountRepository;
        this.invoiceRepository = invoiceRepository;
        this.resolveTransactionCategoryUseCase = resolveTransactionCategoryUseCase;
    }

    @Transactional
    public void execute(ProcessTransactionCreatedCommand command) {

        FinancialConnection connection =
                financialConnectionRepository.findByExternalId(command.itemId())
                        .orElseThrow(() -> new FinancialConnectionNotFoundException("No financial connection found for itemId: " + command.itemId()));


        FinancialAccount account =
                financialAccountRepository
                        .findByExternalId(command.accountId())
                        .orElseThrow(
                                () -> new FinancialAccountNotFoundException("No financial account found for accountId: " + command.accountId())
                        );

        List<ExternalTransaction> transactions =
                transactionProvider.fetchTransactions(
                        command.accountId()
                );
        int savedCount = 0;
        int skippedCount = 0;

        for (ExternalTransaction externalTransaction : transactions) {


            log.info("Processing webhook transaction externalId={} accountId={} providerAccountId={} externalInvoiceId={}",
                    externalTransaction.externalId(), account.getId(),
                    externalTransaction.accountExternalId(), externalTransaction.externalInvoiceId());

            if (transactionRepository.existsByAccountIdAndExternalId(
                    account.getId(), externalTransaction.externalId()
            )) {
                transactionRepository.findByExternalId(externalTransaction.externalId())
                        .filter(transaction -> transaction.getAccountId().equals(account.getId()))
                        .filter(transaction -> transaction.getInvoiceId() == null)
                        .ifPresent(transaction -> {
                            UUID resolvedInvoiceId = resolveInvoiceId(externalTransaction, account);
                            if (resolvedInvoiceId != null) {
                                transaction.setInvoiceId(resolvedInvoiceId);
                                log.info("Backfilling invoice link for webhook transaction externalId={} invoiceId={}",
                                        externalTransaction.externalId(), resolvedInvoiceId);
                                transactionRepository.save(transaction);
                            }
                        });
                skippedCount++;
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
                            categoryId,invoiceId,externalTransaction.transactionStatus());

            log.info("Saving webhook transaction externalId={} externalInvoiceId={} resolvedInvoiceId={}",
                    externalTransaction.externalId(), externalTransaction.externalInvoiceId(), transaction.getInvoiceId());
            transactionRepository.save(transaction);
            savedCount++;

        }

        connection.updateLastSync();

        log.info("Finished execution of ProcessTransactionCreatedCommand. Saved: {}, Skipped (duplicates): {}",
                savedCount, skippedCount);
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
            log.info("Invoice not found for webhook transaction externalId={} externalInvoiceId={} accountId={}",
                    externalTransaction.externalId(), externalTransaction.externalInvoiceId(), account.getId());
        } else {
            log.info("Resolved webhook invoice externalInvoiceId={} to internal invoiceId={} accountId={}",
                    externalTransaction.externalInvoiceId(), invoiceId, account.getId());
        }
        return invoiceId;
    }
}
