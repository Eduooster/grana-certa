package com.granacerta.modules.invoice.web.dto;

import java.util.UUID;

public record PayInvoiceRequest(
        UUID sourceAccountId
) {
}
