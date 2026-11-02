package com.granacerta.modules.transaction.domain.exception;

public class MissingRecurrenceDataException extends RuntimeException {
    public MissingRecurrenceDataException(String message) {
        super(message);
    }
}
