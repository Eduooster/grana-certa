package com.granacerta.modules.financialConnection.application.gateway;

import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;

public interface PluggyWebhookPublisher  {
    void publish(PluggyWebhookCommand command);
}
