package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler;


import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookEvent;

public interface PluggyEventHandler {


    boolean supports(PluggyWebhookEvent event);


    void handle(PluggyWebhookCommand command);
}