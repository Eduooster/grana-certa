package com.granacerta.modules.invoice.web.controller;

import com.granacerta.modules.invoice.application.usecase.*;
import com.granacerta.modules.invoice.web.dto.InvoiceDetailsResponse;
import com.granacerta.modules.invoice.web.dto.InvoiceSummaryResponse;
import com.granacerta.modules.invoice.web.dto.PayInvoiceRequest;
import com.granacerta.modules.invoice.web.mapper.InvoiceWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/invoice")
@RequiredArgsConstructor
public class InvoiceController {


    private final PayInvoiceUseCase payInvoiceUseCase;
    private final ListInvoicesUseCase listInvoicesUseCase;
    private final GetInvoiceByIdUseCase getInvoiceByIdUseCase;
    private final InvoiceWebMapper invoiceWebMapper;

    @PostMapping("/{invoiceId}/payments")
    public ResponseEntity<Void> pay(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID invoiceId,
            @RequestBody PayInvoiceRequest request
    ) {

        PayInvoiceCommand command =
                invoiceWebMapper.toPayCommand(
                        userDetails.getUserId(),
                        invoiceId,
                        request
                );

        payInvoiceUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }


    @GetMapping
        public ResponseEntity<List<InvoiceSummaryResponse>> listInvoices(
                @AuthenticationPrincipal CustomUserDetails userDetails
        ) {
            UUID userId = userDetails.getUserId();

            var result = listInvoicesUseCase.execute(userId);

            return ResponseEntity.ok(
                    result.stream()
                            .map(invoiceWebMapper::toSummaryResponse)
                            .toList()
            );
        }

        @GetMapping("/{invoiceId}")
        public ResponseEntity<InvoiceDetailsResponse> getInvoiceById(
                @PathVariable UUID invoiceId,
                @AuthenticationPrincipal CustomUserDetails userDetails
        ) {
            UUID userId = userDetails.getUserId();

            var result = getInvoiceByIdUseCase.execute(
                    invoiceId,
                    userId
            );

            return ResponseEntity.ok(
                    invoiceWebMapper.toDetailsResponse(result)
            );
        }

}
