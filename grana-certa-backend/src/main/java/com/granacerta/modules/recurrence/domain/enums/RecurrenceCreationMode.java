package com.granacerta.modules.recurrence.domain.enums;

/** Identifies the operation that owns a recurrence idempotency key. */
public enum RecurrenceCreationMode {
    STANDALONE,
    WITH_INITIAL_TRANSACTION
}
