package com.granacerta.modules.financialAccount.web.dto;

import java.util.List;

public record ListFinancialAccountsResponse(
        List<FinancialAccountItemResponse> accounts
) {}
