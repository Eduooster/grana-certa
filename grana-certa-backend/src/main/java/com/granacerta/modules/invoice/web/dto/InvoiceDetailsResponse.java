package com.granacerta.modules.invoice.web.dto;

import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public record InvoiceDetailsResponse(
        UUID id,
        UUID accountId,
        String accountName,
        YearMonth referenceMonth,
        InvoiceStatus status,
        LocalDate openingDate,
        LocalDate closingDate,
        LocalDate dueDate,
        BigDecimal totalAmount,
        List<InvoiceTransactionResponse> transactions
) {}