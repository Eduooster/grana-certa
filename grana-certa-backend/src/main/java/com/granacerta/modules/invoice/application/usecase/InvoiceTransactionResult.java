package com.granacerta.modules.invoice.application.usecase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceTransactionResult(
        UUID id,
        String description,
        BigDecimal amount,
        LocalDate transactionDate,
        UUID categoryId
) {}
