package com.granacerta.modules.dashboard.infra.projection;

import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface RecentTransactionProjection {

    UUID getTransactionId();

    String getName();

    TransactionType getType();

    BigDecimal getAmount();

    LocalDate getTransactionDate();

    String getCategoryName();
}
