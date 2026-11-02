package com.granacerta.modules.transaction.domain.exception;

public class UnsupportedTransactionAccountException extends RuntimeException {
    public UnsupportedTransactionAccountException(String message) {
        super(message);
    }
}
