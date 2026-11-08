package com.granacerta.modules.dashboard.infra.projection;

import java.math.BigDecimal;

public interface MonthlyOverviewProjection {

    BigDecimal getTotalIncome();

    BigDecimal getTotalExpense();

    BigDecimal getMonthlyResult();

    String getReferenceMonth();
}