package com.granacerta.modules.financialConnection.infra.external.pluggy.client.service;

import ai.pluggy.client.PluggyClient;
import ai.pluggy.client.request.TransactionsCursorSearchRequest;
import ai.pluggy.client.response.ErrorResponse;
import ai.pluggy.client.response.TransactionsCursorResponse;
import com.granacerta.modules.financialConnection.application.gateway.ExternalTransaction;
import com.granacerta.modules.financialConnection.application.gateway.FinancialTransactionProviderGateway;
import com.granacerta.modules.financialConnection.infra.adapter.PluggyTransactionMapper;


import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import retrofit2.Call;
import retrofit2.Response;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j


public class PluggyTransactionsClient  implements FinancialTransactionProviderGateway {

    private final PluggyClient pluggyClient;
    private static final String clientId=  System.getenv("PLUGGY_CLIENT_ID");
    private static final String clientSecret=  System.getenv("PLUGGY_CLIENT_SECRET");
    private final PluggyTransactionMapper pluggyTransactionMapper ;



    public PluggyTransactionsClient(PluggyTransactionMapper pluggyTransactionMapper) {
        this.pluggyTransactionMapper = pluggyTransactionMapper;
        if (clientId == null || clientSecret == null) {
            throw new IllegalStateException("Environment variables not set");
        }



        this.pluggyClient = PluggyClient.builder()
                .clientIdAndSecret(clientId, clientSecret)
                .build();

    }


    @Override
    public List<ExternalTransaction> fetchTransactions(String accountId) {

        Objects.requireNonNull(
                accountId,
                "A conta é obrigatória para buscar as transações"
        );



        List<ExternalTransaction> transactions = new ArrayList<>();
        String next = null;

        try {
            do {
                Call<TransactionsCursorResponse> call;

                if (next == null) {
                    call = pluggyClient.service()
                            .getTransactionsV2(accountId);
                } else {
                    TransactionsCursorSearchRequest request =
                            new TransactionsCursorSearchRequest()
                                    .after(next);

                    call = pluggyClient.service()
                            .getTransactionsV2(accountId, request);
                }

                Response<TransactionsCursorResponse> response =
                        call.execute();

                if (!response.isSuccessful() || response.body() == null) {

                    ErrorResponse error =
                            pluggyClient.parseError(response);

                    String errorMessage =
                            error != null && error.getMessage() != null
                                    ? error.getMessage()
                                    : "Status HTTP " + response.code();



                    throw new RuntimeException(
                            "Erro na API da Pluggy (" + accountId + "): "
                                    + errorMessage
                    );
                }

                TransactionsCursorResponse body = response.body();

                transactions.addAll(
                        pluggyTransactionMapper.toExternalTransactions(body)
                );

                next = extractAfterCursor(body.getNext());



            } while (next != null);

            return transactions;

        } catch (Exception e) {



            throw new RuntimeException(
                    "Falha de integração ao solicitar as transações da API: "
                            + accountId,
                    e
            );
        }
    }

    private String extractAfterCursor(String next) {
        if (next == null || next.isBlank()) {
            return null;
        }

        String query = next.startsWith("?")
                ? next.substring(1)
                : URI.create(next).getRawQuery();

        if (query == null) {
            return null;
        }

        return Arrays.stream(query.split("&"))
                .map(param -> param.split("=", 2))
                .filter(param -> param.length == 2)
                .filter(param -> param[0].equals("after"))
                .map(param -> URLDecoder.decode(
                        param[1],
                        StandardCharsets.UTF_8
                ))
                .findFirst()
                .orElse(null);
    }

}
