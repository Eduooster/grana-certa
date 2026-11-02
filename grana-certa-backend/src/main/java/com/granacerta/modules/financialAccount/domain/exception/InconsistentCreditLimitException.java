package com.granacerta.modules.financialAccount.domain.exception;

public class InconsistentCreditLimitException extends RuntimeException {
    public InconsistentCreditLimitException(String message) {
        super(message);
    }
}
