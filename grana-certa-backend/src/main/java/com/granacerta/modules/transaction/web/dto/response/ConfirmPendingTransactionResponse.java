package com.granacerta.modules.transaction.web.dto.response;

import com.granacerta.modules.transaction.domain.enums.TransactionStatus;

import java.util.UUID;

public record ConfirmPendingTransactionResponse(
        UUID transactionId,
        TransactionStatus status
) {
}
