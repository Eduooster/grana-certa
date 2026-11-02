package com.granacerta.modules.financialConnection.infra.external.pluggy.client.service;

import com.granacerta.modules.category.application.usecase.ResolveTransactionCategoryUseCase;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;
import com.granacerta.modules.financialConnection.application.gateway.FinancialAccountProviderGateway;
import com.granacerta.modules.financialConnection.application.gateway.FinancialConnectionProviderGateway;
import com.granacerta.modules.financialConnection.application.gateway.FinancialTransactionProviderGateway;
import com.granacerta.modules.financialConnection.application.service.FinancialConnectionApplicationService;
import com.granacerta.modules.financialConnection.application.usecase.Imports.ImportCreditCardInvoicesUseCase;
import com.granacerta.modules.financialConnection.application.usecase.Imports.ImportFinancialAccountsUseCase;
import com.granacerta.modules.financialConnection.application.usecase.Imports.ImportTransactionsUseCase;
import com.granacerta.modules.financialConnection.application.usecase.Process.ProcessFinancialConnectionCreatedUseCase;
import com.granacerta.modules.financialConnection.application.usecase.Process.ProcessTransactionCreatedUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.CreateFinancialConnectionUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.GenerateConnectionTokenUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.HandleFinancialConnectionUpdateUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.SynchronizeFinancialConnectionUseCase;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.SynchronizePartiallyUpdatedProducts;
import com.granacerta.modules.financialConnection.application.usecase.SyncConnection.UpdateConnectionStatusUseCase;
import com.granacerta.modules.financialConnection.domain.repository.FinancialConnectionRepository;
import com.granacerta.modules.financialConnection.infra.adapter.PluggyBillMapper;
import com.granacerta.modules.financialConnection.infra.adapter.PluggyFinancialAccountMapper;
import com.granacerta.modules.financialConnection.infra.adapter.PluggyFinancialConnectionMapper;
import com.granacerta.modules.financialConnection.infra.adapter.PluggyTransactionMapper;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.dispatcher.ItemStatusDispatcher;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.dispatcher.PluggyWebhookDispatcher;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemCreatedHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemErrorEventHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemLoginSucceededEventHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemStatusHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemUpdatedEventHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.ItemWaitingUserEventHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.PluggyEventHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.TranscationsCreatedHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.handler.UpdatedItemStatusHandler;
import com.granacerta.modules.financialConnection.infra.external.pluggy.webhook.mapper.PluggyWebhookMapper;
import com.granacerta.modules.financialConnection.messaging.consumer.PluggyWebhookConsumer;
import com.granacerta.modules.financialConnection.messaging.publisher.PluggyWebhookRabbitPublisher;
import com.granacerta.modules.financialInstitution.domain.repository.FinancialInstitutionRepository;
import com.granacerta.modules.invoice.domain.repository.InvoiceRepository;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import java.util.List;
import org.mapstruct.factory.Mappers;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        prefix = "integration.pluggy",
        name = "enabled",
        havingValue = "true"
)

public class PluggyConfig {

    @Bean
    public PluggyConnectionClient pluggyConnectionClient(PluggyFinancialConnectionMapper mapper) {
        return new PluggyConnectionClient(mapper);
    }

    @Bean
    public PluggyTransactionsClient pluggyTransactionClient(PluggyTransactionMapper mapper) {
        return new PluggyTransactionsClient(mapper);
    }

    @Bean
    public PluggyFinancialAccountClient pluggyAccountClient(
            PluggyFinancialAccountMapper mapper,
            PluggyBillMapper billMapper
    ) {
        return new PluggyFinancialAccountClient(mapper, billMapper);
    }

    @Bean
    public CreateFinancialConnectionUseCase createFinancialConnectionUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialInstitutionRepository financialInstitutionRepository,
            FinancialConnectionProviderGateway financialConnectionProviderGateway
    ) {
        return new CreateFinancialConnectionUseCase(
                financialConnectionRepository,
                financialInstitutionRepository,
                financialConnectionProviderGateway
        );
    }

    @Bean
    public ImportFinancialAccountsUseCase importFinancialAccountsUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialAccountRepository financialAccountRepository,
            FinancialAccountProviderGateway financialAccountProviderGateway,
            ImportCreditCardInvoicesUseCase importCreditCardInvoicesUseCase
    ) {
        return new ImportFinancialAccountsUseCase(
                financialConnectionRepository,
                financialAccountRepository,
                financialAccountProviderGateway,
                importCreditCardInvoicesUseCase
        );
    }

    @Bean
    public ImportCreditCardInvoicesUseCase importCreditCardInvoicesUseCase(
            FinancialAccountRepository financialAccountRepository,
            FinancialAccountProviderGateway financialAccountProviderGateway,
            InvoiceRepository invoiceRepository,
            FinancialConnectionRepository financialConnectionRepository
    ) {
        return new ImportCreditCardInvoicesUseCase(
                financialAccountRepository,
                financialAccountProviderGateway,
                invoiceRepository,
                financialConnectionRepository
        );
    }

    @Bean
    public GenerateConnectionTokenUseCase generateConnectionTokenUseCase(
            FinancialConnectionProviderGateway financialConnectionProviderGateway
    ) {
        return new GenerateConnectionTokenUseCase(financialConnectionProviderGateway);
    }

    @Bean
    public ProcessFinancialConnectionCreatedUseCase handleItemCreatedUseCase(
            FinancialConnectionApplicationService financialConnectionApplicationService,
            FinancialConnectionProviderGateway financialConnectionProviderGateway
    ) {
        return new ProcessFinancialConnectionCreatedUseCase(
                financialConnectionApplicationService,
                financialConnectionProviderGateway
        );
    }

    @Bean
    public ImportTransactionsUseCase importTransactionsUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialTransactionProviderGateway financialTransactionProviderGateway,
            FinancialAccountRepository financialAccountRepository,
            ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase,
            TransactionRepository transactionRepository,
            InvoiceRepository invoiceRepository
    ) {
        return new ImportTransactionsUseCase(
                financialConnectionRepository,
                financialTransactionProviderGateway,
                financialAccountRepository,
                resolveTransactionCategoryUseCase,
                transactionRepository,
                invoiceRepository
        );
    }

    @Bean
    public SynchronizeFinancialConnectionUseCase syncFinancialConnectionUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            ImportFinancialAccountsUseCase importFinancialAccountsUseCase,
            ImportTransactionsUseCase importTransactionsUseCase,
            ImportCreditCardInvoicesUseCase importCreditCardInvoicesUseCase
    ) {
        return new SynchronizeFinancialConnectionUseCase(
                financialConnectionRepository,
                importFinancialAccountsUseCase,
                importTransactionsUseCase,
                importCreditCardInvoicesUseCase
        );
    }

    @Bean
    public ProcessTransactionCreatedUseCase processTransactionCreatedUseCase(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialTransactionProviderGateway financialTransactionProviderGateway,
            TransactionRepository transactionRepository,
            FinancialAccountRepository financialAccountRepository,
            InvoiceRepository invoiceRepository,
            ResolveTransactionCategoryUseCase resolveTransactionCategoryUseCase
    ) {
        return new ProcessTransactionCreatedUseCase(
                financialConnectionRepository,
                financialTransactionProviderGateway,
                transactionRepository,
                financialAccountRepository,
                invoiceRepository,
                resolveTransactionCategoryUseCase
        );
    }

    @Bean
    public UpdateConnectionStatusUseCase updateConnectionStatusUseCase(
            FinancialConnectionRepository financialConnectionRepository
    ) {
        return new UpdateConnectionStatusUseCase(financialConnectionRepository);
    }

    @Bean
    public HandleFinancialConnectionUpdateUseCase handleFinancialConnectionUpdateUseCase(
            ItemStatusDispatcher itemStatusDispatcher,
            FinancialConnectionProviderGateway financialConnectionProviderGateway
    ) {
        return new HandleFinancialConnectionUpdateUseCase(itemStatusDispatcher, financialConnectionProviderGateway);
    }

    @Bean
    public SynchronizePartiallyUpdatedProducts synchronizePartiallyUpdatedProducts(
            ImportTransactionsUseCase importTransactionsUseCase,
            ImportFinancialAccountsUseCase importFinancialAccountsUseCase,
            ImportCreditCardInvoicesUseCase importCreditCardInvoicesUseCase
    ) {
        return new SynchronizePartiallyUpdatedProducts(
                importTransactionsUseCase,
                importFinancialAccountsUseCase,
                importCreditCardInvoicesUseCase
        );
    }

    @Bean
    public ItemCreatedHandler itemCreatedHandler(
            ProcessFinancialConnectionCreatedUseCase processFinancialConnectionCreatedUseCase,
            SynchronizeFinancialConnectionUseCase synchronizeFinancialConnectionUseCase,
            FinancialConnectionProviderGateway financialConnectionProviderGateway,
            ItemUpdatedEventHandler itemUpdatedEventHandler
    ) {
        return new ItemCreatedHandler(
                processFinancialConnectionCreatedUseCase,
                synchronizeFinancialConnectionUseCase,
                financialConnectionProviderGateway,
                itemUpdatedEventHandler
        );
    }

    @Bean
    public ItemErrorEventHandler itemErrorEventHandler(
            UpdateConnectionStatusUseCase updateConnectionStatusUseCase
    ) {
        return new ItemErrorEventHandler(updateConnectionStatusUseCase);
    }

    @Bean
    public ItemLoginSucceededEventHandler itemLoginSucceededEventHandler(
            ProcessFinancialConnectionCreatedUseCase processFinancialConnectionCreatedUseCase
    ) {
        return new ItemLoginSucceededEventHandler(processFinancialConnectionCreatedUseCase);
    }

    @Bean
    public ItemUpdatedEventHandler itemUpdatedEventHandler(
            HandleFinancialConnectionUpdateUseCase handleFinancialConnectionUpdateUseCase
    ) {
        return new ItemUpdatedEventHandler(handleFinancialConnectionUpdateUseCase);
    }

    @Bean
    public ItemWaitingUserEventHandler itemWaitingUserEventHandler(
            UpdateConnectionStatusUseCase updateConnectionStatusUseCase
    ) {
        return new ItemWaitingUserEventHandler(updateConnectionStatusUseCase);
    }

    @Bean
    public TranscationsCreatedHandler transcationsCreatedHandler(
            ProcessTransactionCreatedUseCase processTransactionCreatedUseCase
    ) {
        return new TranscationsCreatedHandler(processTransactionCreatedUseCase);
    }

    @Bean
    public UpdatedItemStatusHandler updatedItemStatusHandler(
            SynchronizeFinancialConnectionUseCase synchronizeFinancialConnectionUseCase,
            SynchronizePartiallyUpdatedProducts synchronizePartiallyUpdatedProducts
    ) {
        return new UpdatedItemStatusHandler(synchronizeFinancialConnectionUseCase, synchronizePartiallyUpdatedProducts);
    }

    @Bean
    public ItemStatusDispatcher itemStatusDispatcher(List<ItemStatusHandler> handlers) {
        return new ItemStatusDispatcher(handlers);
    }

    @Bean
    public PluggyWebhookDispatcher pluggyWebhookDispatcher(List<PluggyEventHandler> handlers) {
        return new PluggyWebhookDispatcher(handlers);
    }

    @Bean
    public PluggyBillMapper pluggyBillMapper() {
        return new PluggyBillMapper();
    }

    @Bean
    public PluggyFinancialAccountMapper pluggyFinancialAccountMapper() {
        return new PluggyFinancialAccountMapper();
    }

    @Bean
    public PluggyFinancialConnectionMapper pluggyFinancialConnectionMapper() {
        return new PluggyFinancialConnectionMapper();
    }

    @Bean
    public PluggyTransactionMapper pluggyTransactionMapper() {
        return new PluggyTransactionMapper();
    }

    @Bean
    public FinancialConnectionApplicationService financialConnectionApplicationService(
            FinancialConnectionRepository financialConnectionRepository,
            FinancialInstitutionRepository financialInstitutionRepository
    ) {
        return new FinancialConnectionApplicationService(financialConnectionRepository, financialInstitutionRepository);
    }

    @Bean
    public PluggyWebhookConsumer pluggyWebhookConsumer(PluggyWebhookDispatcher dispatcher) {
        return new PluggyWebhookConsumer(dispatcher);
    }

    @Bean
    public PluggyWebhookRabbitPublisher pluggyWebhookRabbitPublisher(RabbitTemplate rabbitTemplate) {
        return new PluggyWebhookRabbitPublisher(rabbitTemplate);
    }

    @Bean
    public PluggyWebhookMapper pluggyWebhookMapper() {
        return Mappers.getMapper(PluggyWebhookMapper.class);
    }
}
