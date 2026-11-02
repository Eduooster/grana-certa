package com.granacerta.modules.recurrence.domain.exception;

public class InvalidRecurrenceStateException extends RuntimeException {
    public InvalidRecurrenceStateException(String message) {
        super(message);
    }
}
