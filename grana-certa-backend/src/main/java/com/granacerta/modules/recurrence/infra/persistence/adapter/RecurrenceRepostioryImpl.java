package com.granacerta.modules.recurrence.infra.persistence.adapter;

import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import com.granacerta.modules.recurrence.infra.persistence.mapper.RecurrenceEntityMapper;
import com.granacerta.modules.recurrence.infra.persistence.repository.RecurrenceJpaRepository;
import com.granacerta.modules.transaction.domain.exception.IdempotencyConflictException;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RecurrenceRepostioryImpl implements RecurrenceRepository {

    private final RecurrenceEntityMapper recurrenceEntityMapper;
    private final RecurrenceJpaRepository recurrenceJpaRepository;
    @Override
    public Recurrence save(Recurrence recurrence) {
        try {
            // Flush here so a uniqueness race fails before any initial transaction/balance effects.
            return recurrenceEntityMapper.toDomain(recurrenceJpaRepository.saveAndFlush(
                    recurrenceEntityMapper.toEntity(recurrence)));
        } catch (DataIntegrityViolationException exception) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && violation.getConstraintName() != null
                        && violation.getConstraintName().toLowerCase(java.util.Locale.ROOT)
                        .contains("uk_recurrence_user_idempotency_key")) {
                    // The transaction is aborted: propagate a 409, never query it again.
                    throw new IdempotencyConflictException(
                            "Idempotency key was concurrently used for another recurrence operation");
                }
            }
            throw exception;
        }
    }

    @Override
    public Optional<Recurrence> findByUserIdAndIdempotencyKey(UUID userId, UUID idempotencyKey) {
        return recurrenceJpaRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .map(recurrenceEntityMapper::toDomain);
    }

    @Override
    public List<UUID> findDueRecurrenceIds(
            LocalDate referenceDate,
            int limit
    ) {
        return recurrenceJpaRepository.findDueRecurrenceIds(
                RecurrenceStatus.ACTIVE,
                referenceDate,
                PageRequest.of(0, limit)
        );
    }

    @Override
    public Optional<Recurrence> findByIdForUpdate(UUID recurrenceId) {
        return recurrenceJpaRepository
                .findByIdForUpdate(recurrenceId).map(recurrenceEntityMapper::toDomain);
    }

    @Override
    public Optional<Recurrence> findByIdAndUserIdAndStatus(UUID recurrenceId, UUID userId, RecurrenceStatus status) {
        return recurrenceJpaRepository
                .findByIdAndUserIdAndStatus(recurrenceId,
                        userId,status).map(recurrenceEntityMapper::toDomain);
    }

    @Override
    public Optional<Recurrence> findByIdAndUserId(UUID recurrenceId, UUID userId) {
        return recurrenceJpaRepository.findByIdAndUserId(recurrenceId, userId)
                .map(recurrenceEntityMapper::toDomain);
    }

    @Override
    public List<Recurrence> findAllByUserId(UUID userId) {
        return recurrenceJpaRepository.findAllByUserId(userId)
                .stream().map(recurrenceEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Recurrence> findByIdAndUserIdAndStatusForUpdate(
            UUID recurrenceId,
            UUID userId
    ) {
        return recurrenceJpaRepository
                .findByIdAndUserIdAndStatusForUpdate(
                        recurrenceId,
                        userId,
                        RecurrenceStatus.ACTIVE
                ).map(recurrenceEntityMapper::toDomain);
    }
}
