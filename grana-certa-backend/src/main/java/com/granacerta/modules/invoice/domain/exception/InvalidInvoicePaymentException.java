package com.granacerta.modules.invoice.domain.exception;

public class InvalidInvoicePaymentException extends RuntimeException {
    public InvalidInvoicePaymentException(String message) {
        super(message);
    }
}
