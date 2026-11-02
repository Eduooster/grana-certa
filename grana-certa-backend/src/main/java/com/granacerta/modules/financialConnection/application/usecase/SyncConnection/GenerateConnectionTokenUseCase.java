package com.granacerta.modules.financialConnection.application.usecase.SyncConnection;

import com.granacerta.modules.financialConnection.application.gateway.FinancialConnectionProviderGateway;
import com.granacerta.modules.financialConnection.application.usecase.GenerateConnectionTokenCommand;

public class GenerateConnectionTokenUseCase {

    private final FinancialConnectionProviderGateway financialConnectionProviderGateway;

    public GenerateConnectionTokenUseCase(FinancialConnectionProviderGateway financialConnectionProviderGateway) {
        this.financialConnectionProviderGateway = financialConnectionProviderGateway;
    }

    public String execute(GenerateConnectionTokenCommand command) {

        return financialConnectionProviderGateway.generateConnectionToken(
                command.userId()
        );
    }
}