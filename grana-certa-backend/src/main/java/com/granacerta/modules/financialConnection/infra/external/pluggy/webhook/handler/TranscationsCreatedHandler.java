package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.application.usecase.Process.ProcessTransactionCreatedUseCase;
import com.granacerta.modules.financialConnection.application.usecase.ProcessTransactionCreatedCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class TranscationsCreatedHandler implements PluggyEventHandler{

    private final ProcessTransactionCreatedUseCase processTransactionCreatedUseCase;
    @Override
    public boolean supports(PluggyWebhookEvent event) {
        return event == PluggyWebhookEvent.TRANSACTIONS_CREATED;
    }

    @Override
    public void handle(PluggyWebhookCommand command) {

        log.info("Handling transactions created");
        ProcessTransactionCreatedCommand processTransactionCreatedCommand = new ProcessTransactionCreatedCommand(
                command.itemId(), command.accountId(),command.createdTransactionsLink()
        );
       processTransactionCreatedUseCase.execute(processTransactionCreatedCommand);

    }
}
