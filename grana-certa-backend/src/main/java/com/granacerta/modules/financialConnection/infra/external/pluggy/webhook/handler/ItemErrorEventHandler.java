package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.UpdateConnectionStatusCommand;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.UpdateConnectionStatusUseCase;
import com.granacerta.modules.financialConnection.domain.enums.FinancialConnectionStatus;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ItemErrorEventHandler implements PluggyEventHandler {

    private final UpdateConnectionStatusUseCase updateConnectionStatusUseCase;

    @Override
    public boolean supports(PluggyWebhookEvent event) {
        return event == PluggyWebhookEvent.ITEM_ERROR;
    }

    @Override
    public void handle(PluggyWebhookCommand command) {

        UpdateConnectionStatusCommand updateConnectionStatusCommand =
                new UpdateConnectionStatusCommand(
                        command.itemId(),FinancialConnectionStatus.ERROR
                );
        updateConnectionStatusUseCase.execute(
               updateConnectionStatusCommand
        );

    }
}
