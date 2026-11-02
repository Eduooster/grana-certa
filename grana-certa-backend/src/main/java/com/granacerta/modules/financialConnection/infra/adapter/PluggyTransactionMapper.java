package com.granacerta.modules.financialConnection.infra.adapter;

import ai.pluggy.client.response.Transaction;
import ai.pluggy.client.response.TransactionCreditCardMetadata;
import ai.pluggy.client.response.TransactionsCursorResponse;
import ai.pluggy.client.response.TransactionsResponse;
import com.granacerta.modules.financialConnection.application.gateway.ExternalTransaction;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import okhttp3.Cache;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

public class PluggyTransactionMapper {

    public List<ExternalTransaction> toExternalTransactions(
            TransactionsCursorResponse response
    ) {
        return response.getResults()
                .stream()
                .map(this::toExternalTransaction)
                .toList();
    }

    private ExternalTransaction toExternalTransaction(
            Transaction transaction
    ) {
        return new ExternalTransaction(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getDescription(),
                mapAmount(transaction.getAmount()),
                mapDate(transaction.getDate()),
                mapType(transaction.getType()),
                mapExternalInvoiceId(transaction),
                mapToTransactionStatus(transaction)
        );
    }




    private BigDecimal mapAmount(Double amount) {
        return amount != null
                ? BigDecimal.valueOf(amount)
                : null;
    }

    private LocalDate mapDate(String date) {
        return OffsetDateTime.parse(date)
                .toLocalDate();
    }

    private TransactionType mapType(
            ai.pluggy.client.response.TransactionType
                    type
    ) {
        return switch (type) {
            case DEBIT -> TransactionType.EXPENSE;
            case CREDIT -> TransactionType.INCOME;
        };
    }

    private String mapExternalInvoiceId(Transaction transaction) {
        TransactionCreditCardMetadata metadata =
                transaction.getCreditCardMetadata();

        return metadata != null
                ? metadata.getBillId()
                : null;
    }

    private TransactionStatus  mapToTransactionStatus(Transaction transaction) {
        ai.pluggy.client.response.TransactionStatus status = transaction.getStatus();

        return switch (status){
            case PENDING -> TransactionStatus.PENDING;
            case POSTED -> TransactionStatus.POSTED;
        };



    }
}