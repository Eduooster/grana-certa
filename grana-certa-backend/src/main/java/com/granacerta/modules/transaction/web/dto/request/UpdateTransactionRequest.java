package com.granacerta.modules.transaction.web.dto.request;

import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateTransactionRequest(
        UUID categoryId,

        @Size(max = 255)
        String description
) {
}