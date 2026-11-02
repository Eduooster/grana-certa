package com.granacerta.modules.invoice.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceTransactionResponse(
        UUID id,
        String description,
        BigDecimal amount,
        LocalDate transactionDate,
        UUID categoryId
) {}