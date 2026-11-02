package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.application.usecase.Process.ProcessFinancialConnectionCreatedUseCase;

import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ItemLoginSucceededEventHandler implements PluggyEventHandler{

    private final ProcessFinancialConnectionCreatedUseCase processFinancialConnectionCreatedUseCase;



    @Override
    public boolean supports(PluggyWebhookEvent event) {
        {
            return event == PluggyWebhookEvent.LOGIN_SUCCESS;}
    }

    @Override
    public void handle(PluggyWebhookCommand command) {

       processFinancialConnectionCreatedUseCase.execute(command.itemId());

    }
}
