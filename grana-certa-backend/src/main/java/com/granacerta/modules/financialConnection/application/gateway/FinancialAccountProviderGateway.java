package com.granacerta.modules.financialConnection.application.gateway;

import com.granacerta.modules.financialConnection.infra.external.pluggy.client.dto.ExternalFinancialAccount;

import java.util.List;

public interface FinancialAccountProviderGateway {

    List<ExternalFinancialAccount> fetchAccounts(
            String itemId
    );

    List<ExternalInvoice> fetchInvoices(String externalId);
}
