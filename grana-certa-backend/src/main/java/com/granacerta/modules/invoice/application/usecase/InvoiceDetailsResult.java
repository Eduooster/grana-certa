package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public record InvoiceDetailsResult(
        UUID id,
        UUID accountId,
        String accountName,
        YearMonth referenceMonth,
        InvoiceStatus status,
        LocalDate openingDate,
        LocalDate closingDate,
        LocalDate dueDate,
        BigDecimal totalAmount,
        List<InvoiceTransactionResult> transactions
) {}
