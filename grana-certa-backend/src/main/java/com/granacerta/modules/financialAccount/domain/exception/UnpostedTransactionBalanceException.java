package com.granacerta.modules.financialAccount.domain.exception;

public class UnpostedTransactionBalanceException extends RuntimeException {
    public UnpostedTransactionBalanceException(String message) {
        super(message);
    }
}
