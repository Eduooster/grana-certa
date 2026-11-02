package com.granacerta.modules.invoice.web.dto;

import com.granacerta.modules.invoice.domain.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public record InvoiceSummaryResponse(
        UUID id,
        UUID accountId,
        String accountName,
        YearMonth referenceMonth,
        InvoiceStatus status,
        LocalDate dueDate,
        BigDecimal totalAmount
) {}