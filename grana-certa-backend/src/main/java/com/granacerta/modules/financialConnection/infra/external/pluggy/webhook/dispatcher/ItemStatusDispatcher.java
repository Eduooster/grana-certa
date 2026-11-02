package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.dispatcher;

import com.granacerta.modules.financialConnection.infra.external.pluggy.client.dto.ExternalFinancialConnection;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemStatusHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
@RequiredArgsConstructor
@Slf4j
public class ItemStatusDispatcher {

    private final List<ItemStatusHandler> handlers;

    public void dispatch(ExternalFinancialConnection connection) {
        handlers.stream()
                .filter(handler -> handler.supports(connection.financialConnectionStatus()))
                .findFirst()
                .ifPresentOrElse(
                        handler -> handler.handle(connection),
                        () -> log.warn(
                                "Nenhum handler implementado para o status: {}",
                                connection.financialConnectionStatus()
                        )
                );
    }
}
