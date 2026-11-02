package com.granacerta.modules.recurrence.infra.persistence.adapter;

import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.domain.repository.RecurrenceRepository;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import com.granacerta.modules.recurrence.infra.persistence.mapper.RecurrenceEntityMapper;
import com.granacerta.modules.recurrence.infra.persistence.repository.RecurrenceJpaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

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
        return recurrenceEntityMapper.toDomain(recurrenceJpaRepository.save(recurrenceEntityMapper.toEntity(recurrence)));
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
}
