package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.domain.enums.FinancialConnectionStatus;
import com.granacerta.modules.financialConnection.infra.external.pluggy.client.dto.ExternalFinancialConnection;

public interface ItemStatusHandler {

    boolean supports(FinancialConnectionStatus status);


    void handle(ExternalFinancialConnection connection);


}
