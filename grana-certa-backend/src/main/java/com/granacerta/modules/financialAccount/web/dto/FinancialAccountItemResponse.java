package com.granacerta.modules.financialAccount.web.dto;

import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;

import java.math.BigDecimal;
import java.util.UUID;

public record FinancialAccountItemResponse(
        UUID id,
        String name,
        FinancialAccountType type,
        BigDecimal balance,
        FinancialAccountStatus status
) {}
