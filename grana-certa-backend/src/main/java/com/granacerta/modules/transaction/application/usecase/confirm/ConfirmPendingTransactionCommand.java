package com.granacerta.modules.transaction.application.usecase.confirm;

import java.util.UUID;

public record ConfirmPendingTransactionCommand(
        UUID transactionId,
        UUID userId
) {}