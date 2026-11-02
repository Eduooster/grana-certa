package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;

import com.granacerta.modules.financialConnection.application.gateway.FinancialConnectionProviderGateway;
import com.granacerta.modules.financialConnection.application.usecase.Process.ProcessFinancialConnectionCreatedUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.SynchronizeFinancialConnectionUseCase;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ItemCreatedHandler implements  PluggyEventHandler {

    private final ProcessFinancialConnectionCreatedUseCase processFinancialConnectionCreatedUseCase;

    private final SynchronizeFinancialConnectionUseCase synchronizeFinancialConnectionUseCase;
    private final FinancialConnectionProviderGateway financialConnectionProviderGateway;
    private final ItemUpdatedEventHandler itemUpdatedEventHandler;


    @Override
    public boolean supports(PluggyWebhookEvent event) {
        return event == PluggyWebhookEvent.ITEM_CREATED;
    }

    @Override
    public void handle(PluggyWebhookCommand command) {



        processFinancialConnectionCreatedUseCase.execute(command.itemId());



        //tudo a partir daqui é temporario!

        itemUpdatedEventHandler.handle(command);


//        ExternalFinancialConnection externalFinancialConnection= financialConnectionProviderGateway.getItemDetails(command.itemId());
//
//        log.info(externalFinancialConnection.toString());
//
//
//
//
//        if (externalFinancialConnection.financialConnectionStatus() == FinancialConnectionStatus.CONNECTED && externalFinancialConnection.connectionExecutionResult() == ConnectionExecutionResult.SUCCESS) {
//            synchronizeFinancialConnectionUseCase.execute(externalFinancialConnection);
//        }



    }
}
