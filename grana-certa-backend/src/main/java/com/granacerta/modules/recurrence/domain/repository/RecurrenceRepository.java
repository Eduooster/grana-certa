package com.granacerta.modules.recurrence.domain.repository;

import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;


import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecurrenceRepository {
    Recurrence save(Recurrence recurrence);

    Optional<Recurrence> findByUserIdAndIdempotencyKey(UUID userId, UUID idempotencyKey);

    List<UUID> findDueRecurrenceIds(
            LocalDate referenceDate,
            int limit
    );

    Optional<Recurrence> findByIdForUpdate(UUID recurrenceId);

    Optional<Recurrence> findByIdAndUserId(UUID recurrenceId, UUID userId);

    Optional<Recurrence> findByIdAndUserIdAndStatus(
            UUID recurrenceId,
            UUID userId,
            RecurrenceStatus status
    );

    List<Recurrence> findAllByUserId(UUID userId);

    Optional<Recurrence> findByIdAndUserIdAndStatusForUpdate(
            UUID recurrenceId,
            UUID userId
    );
}
