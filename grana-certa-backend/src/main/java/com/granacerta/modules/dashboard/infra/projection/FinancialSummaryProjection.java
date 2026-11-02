package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;

public interface FinancialSummaryProjection {

    BigDecimal getTotalBalance();
    BigDecimal getCommittedBalance();
    BigDecimal getEstimatedAvailableBalance();

    long getConsideredAccountsCount();
}
