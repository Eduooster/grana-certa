package com.granacerta.modules.financialAccount.application.usecase;

import java.util.List;

public record ListFinancialAccountsResult(
        List<FinancialAccountItemResult> accounts
) {}