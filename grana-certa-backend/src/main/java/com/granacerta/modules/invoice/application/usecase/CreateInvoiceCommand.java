package com.granacerta.modules.invoice.application.usecase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateInvoiceCommand(
        UUID userId,
        UUID accountId,
        LocalDate openingDate,
        LocalDate closingDate,
        LocalDate dueDate,
        BigDecimal totalAmount
) {
}
