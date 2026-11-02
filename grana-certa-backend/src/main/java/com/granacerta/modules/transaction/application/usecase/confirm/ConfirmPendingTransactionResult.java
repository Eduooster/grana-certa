package com.granacerta.modules.transaction.application.usecase.confirm;

import com.granacerta.modules.transaction.domain.enums.TransactionStatus;

import java.util.UUID;

public record ConfirmPendingTransactionResult(
        UUID transactionId,
        TransactionStatus status
) {}