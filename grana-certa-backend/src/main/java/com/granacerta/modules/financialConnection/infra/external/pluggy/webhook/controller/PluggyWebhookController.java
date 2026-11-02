package com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.granacerta.modules.financialConnection.application.gateway.PluggyWebhookPublisher;
import com.granacerta.modules.financialConnection.infra.external.pluggy.domain.PluggyWebhookCommand;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.dto.PluggyWebhookPayload;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.mapper.PluggyWebhookMapper;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.dispatcher.PluggyWebhookDispatcher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@ConditionalOnProperty(prefix = "integration.pluggy", name = "enabled", havingValue = "true")
@RestController
@RequestMapping("/api/webhooks/pluggy")
@RequiredArgsConstructor
@Slf4j
public class PluggyWebhookController {

    private final PluggyWebhookDispatcher dispatcher;
    private final PluggyWebhookMapper mapper;
    private final PluggyWebhookPublisher publisher;


    @PostMapping
    public ResponseEntity<Void> handle(
            @RequestBody PluggyWebhookPayload request
    ) {
        log.info("Handling request {}", request.toString());
            PluggyWebhookCommand command = mapper.toCommand(request);
            publisher.publish(command);

            return ResponseEntity.ok(   ).build();

    }


}
