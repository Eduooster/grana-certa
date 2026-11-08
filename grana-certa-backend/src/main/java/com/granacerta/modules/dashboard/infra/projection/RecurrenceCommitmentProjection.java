package com.granacerta.modules.dashboard.infra.projection;

import com.granacerta.modules.recurrence.domain.enums.RecurrenceFrequency;
import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface RecurrenceCommitmentProjection {

    UUID getId();

    BigDecimal getAmount();

    String getDescription();

    String getCategoryName();

    LocalDate getStartDate();

    LocalDate getEndDate();

    RecurrenceFrequency getFrequency();

    TransactionType getTransactionType();

    Integer getIntervalValue();

    LocalDate getNextOccurrence();

}
