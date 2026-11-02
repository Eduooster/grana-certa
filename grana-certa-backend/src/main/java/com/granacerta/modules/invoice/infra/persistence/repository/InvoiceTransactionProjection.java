package com.granacerta.modules.invoice.infra.persistence.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface InvoiceTransactionProjection {

    UUID getId();
    String getDescription();
    BigDecimal getAmount();
    LocalDate getTransactionDate();
    UUID getCategoryId();
}
