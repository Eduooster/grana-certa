package com.granacerta.modules.invoice.application.usecase;

import java.util.UUID;

public record CloseInvoiceCommand(UUID userId, UUID invoiceId) {
}
