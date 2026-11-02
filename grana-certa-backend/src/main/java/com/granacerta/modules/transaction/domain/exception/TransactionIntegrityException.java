package com.granacerta.modules.transaction.domain.exception;

public class TransactionIntegrityException extends RuntimeException {
    public TransactionIntegrityException(String message) {
        super(message);
    }
}
