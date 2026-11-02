package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.HandleFinancialConnectionUpdateUseCase;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ItemUpdatedEventHandler implements PluggyEventHandler {

    private final HandleFinancialConnectionUpdateUseCase handleFinancialConnectionUpdateUseCase;


    @Override
    public boolean supports(PluggyWebhookEvent event) {
        return event == PluggyWebhookEvent.ITEM_UPDATED;
    }

    @Override
    public void handle(PluggyWebhookCommand command) {
        handleFinancialConnectionUpdateUseCase.execute(command.itemId());


    }
}
