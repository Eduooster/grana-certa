package com.granacerta.modules.invoice.application.usecase;

import com.granacerta.modules.invoice.web.dto.PayInvoiceRequest;

import java.util.UUID;

public record PayInvoiceCommand(
        UUID userId,
        UUID invoiceId,
        UUID sourceAccountId
) {
}
