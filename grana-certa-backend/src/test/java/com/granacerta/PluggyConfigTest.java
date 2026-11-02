package com.granacerta;

import com.granacerta.modules.category.application.usecase.ResolveTransactionCategoryUseCase;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialConnection.domain.repository.FinancialConnectionRepository;
import com.granacerta.modules.financialConnection.infra.external.pluggy.client.service.*;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.controller.PluggyWebhookController;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemStatusHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.PluggyEventHandler;
import com.granacerta.modules.financialConnection.messaging.PluggyRabbitConfiguration;
import com.granacerta.modules.financialConnection.web.controller.FinancialConnectionController;
import com.granacerta.modules.financialConnection.web.mapper.FinancialConnectionWebMapper;
import com.granacerta.modules.financialInstitution.domain.repository.FinancialInstitutionRepository;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;

class PluggyConfigTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PluggyConfig.class, PluggyRabbitConfiguration.class,
                    PluggyWebhookController.class, FinancialConnectionController.class);

    @Test
    void missingOrDisabledPropertyDoesNotRequireIntegrationDependencies() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(PluggyConnectionClient.class)
                    .doesNotHaveBean(PluggyWebhookController.class)
                    .doesNotHaveBean(FinancialConnectionController.class);
        });
        runner.withPropertyValues("integration.pluggy.enabled=false").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(PluggyConfig.class)
                    .doesNotHaveBean(PluggyRabbitConfiguration.class)
                    .doesNotHaveBean(PluggyWebhookController.class)
                    .doesNotHaveBean(FinancialConnectionController.class);
        });
    }

    @Test
    void enabledPropertyWiresAllIntegrationBeansExactlyOnce() {
        // Intercept SDK client construction so this wiring test needs no credentials or network.
        try (var connections = mockConstruction(PluggyConnectionClient.class);
             var accounts = mockConstruction(PluggyFinancialAccountClient.class);
             var transactions = mockConstruction(PluggyTransactionsClient.class)) {
            runner.withPropertyValues("integration.pluggy.enabled=true")
                    .withBean(FinancialConnectionRepository.class, () -> mock(FinancialConnectionRepository.class))
                    .withBean(FinancialInstitutionRepository.class, () -> mock(FinancialInstitutionRepository.class))
                    .withBean(FinancialAccountRepository.class, () -> mock(FinancialAccountRepository.class))
                    .withBean(TransactionRepository.class, () -> mock(TransactionRepository.class))
                    .withBean(InvoiceRepository.class, () -> mock(InvoiceRepository.class))
                    .withBean(ResolveTransactionCategoryUseCase.class, () -> mock(ResolveTransactionCategoryUseCase.class))
                    .withBean(ConnectionFactory.class, () -> mock(ConnectionFactory.class))
                    .withBean(FinancialConnectionWebMapper.class, () -> mock(FinancialConnectionWebMapper.class))
                    .run(context -> {
                        assertThat(context).hasNotFailed();
                        for (var method : PluggyConfig.class.getDeclaredMethods()) {
                            if (method.isAnnotationPresent(Bean.class)) {
                                assertThat(context.getBeansOfType(method.getReturnType())).hasSize(1);
                            }
                        }
                        assertThat(context.getBeansOfType(PluggyEventHandler.class)).hasSize(6);
                        assertThat(context.getBeansOfType(ItemStatusHandler.class)).hasSize(1);
                        assertThat(context).hasSingleBean(PluggyWebhookController.class)
                                .hasSingleBean(FinancialConnectionController.class);
                        assertThat(context.containsBean("pluggyWebhookQueue")).isTrue();
                        assertThat(context.containsBean("pluggyWebhookBinding")).isTrue();
                        assertThat(connections.constructed()).hasSize(1);
                        assertThat(accounts.constructed()).hasSize(1);
                        assertThat(transactions.constructed()).hasSize(1);
                    });
        }
    }
}
