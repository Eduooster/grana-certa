package com.granacerta.modules.recurrence.domain.exception;

public class RecurrenceNotFoundException extends RuntimeException {
    public RecurrenceNotFoundException(String message) {
        super(message);
    }
}
