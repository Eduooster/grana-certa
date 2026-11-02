package com.granacerta.modules.invoice.web.mapper;

import com.granacerta.modules.invoice.application.usecase.*;
import com.granacerta.modules.invoice.web.dto.InvoiceDetailsResponse;
import com.granacerta.modules.invoice.web.dto.InvoiceSummaryResponse;
import com.granacerta.modules.invoice.web.dto.InvoiceTransactionResponse;
import com.granacerta.modules.invoice.web.dto.PayInvoiceRequest;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper (componentModel = "spring")
public interface InvoiceWebMapper {



    CloseInvoiceCommand toCloseCommand(UUID userId, UUID invoiceId);

    PayInvoiceCommand toPayCommand(UUID userId, UUID invoiceId, PayInvoiceRequest request);

    InvoiceSummaryResponse toSummaryResponse(
            InvoiceSummaryResult result
    );

    InvoiceDetailsResponse toDetailsResponse(
            InvoiceDetailsResult result
    );

    InvoiceTransactionResponse toTransactionResponse(
            InvoiceTransactionResult result
    );
}
