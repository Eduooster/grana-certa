package com.granacerta.modules.invoice.domain.exception;

public class InvalidInvoiceStatusTransitionException extends RuntimeException {
    public InvalidInvoiceStatusTransitionException(String message) {
        super(message);
    }
}
