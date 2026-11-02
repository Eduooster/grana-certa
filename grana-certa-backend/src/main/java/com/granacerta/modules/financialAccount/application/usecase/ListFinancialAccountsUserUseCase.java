package com.granacerta.modules.financialAccount.application.usecase;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.repository.FinancialAccountRepository;

import java.util.List;
import java.util.UUID;

public class ListFinancialAccountsUserUseCase {

    private final FinancialAccountRepository financialAccountRepository;

    public ListFinancialAccountsUserUseCase(FinancialAccountRepository financialAccountRepository) {
        this.financialAccountRepository = financialAccountRepository;
    }

    public ListFinancialAccountsResult execute(UUID userId) {

        List<FinancialAccount> accounts =
                financialAccountRepository.findAllByUserId(userId);

        List<FinancialAccountItemResult> items = accounts.stream()
                .map(account -> new FinancialAccountItemResult(
                        account.getId(),
                        account.getName(),
                        account.getType(),
                        account.getBalance(),
                        account.getStatus()
                ))
                .toList();

        return new ListFinancialAccountsResult(items);
    }


}
