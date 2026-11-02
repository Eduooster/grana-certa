package com.granacerta.modules.transfer.application.usecase;

import java.util.UUID;

public record DeleteTransferCommand(
        UUID transferId,
        UUID userId
) {}
