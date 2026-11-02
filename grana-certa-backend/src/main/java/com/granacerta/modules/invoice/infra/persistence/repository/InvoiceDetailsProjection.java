package com.granacerta.modules.invoice.infra.persistence.repository;

import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public interface InvoiceDetailsProjection {

    UUID getId();
    UUID getAccountId();
    String getAccountName();
    YearMonth getReferenceMonth();
    InvoiceStatus getStatus();
    LocalDate getOpeningDate();
    LocalDate getClosingDate();
    LocalDate getDueDate();
    BigDecimal getTotalAmount();
}
