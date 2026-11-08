package com.granacerta.modules.dashboard.web.dto;

import com.granacerta.modules.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecentTransactionResponse(
        UUID transactionId,
        String name,
        TransactionType type,
        BigDecimal amount,
        LocalDate transactionDate,
        String categoryName
) {
}