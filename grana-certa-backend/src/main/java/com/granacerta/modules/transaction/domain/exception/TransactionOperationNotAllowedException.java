package com.granacerta.modules.transaction.domain.exception;

public class TransactionOperationNotAllowedException extends RuntimeException {
    public TransactionOperationNotAllowedException(String message) {
        super(message);
    }
}
