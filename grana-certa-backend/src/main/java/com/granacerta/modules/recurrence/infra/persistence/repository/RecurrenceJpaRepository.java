package com.granacerta.modules.recurrence.infra.persistence.repository;

import com.granacerta.modules.recurrence.domain.enums.RecurrenceStatus;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.nio.channels.FileChannel;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecurrenceJpaRepository extends JpaRepository<RecurrenceEntity, UUID> {

    Optional<RecurrenceEntity> findByUserIdAndIdempotencyKey(UUID userId, UUID idempotencyKey);

    @Query("""
    SELECT r.id
    FROM RecurrenceEntity r
    WHERE r.status = :status
      AND r.nextOccurrence <= :referenceDate
    ORDER BY r.nextOccurrence ASC, r.id ASC
    """)
    List<UUID> findDueRecurrenceIds(
            @Param("status") RecurrenceStatus status,
            @Param("referenceDate") LocalDate referenceDate,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r
    FROM RecurrenceEntity r
    WHERE r.id = :recurrenceId
    """)
    Optional<RecurrenceEntity> findByIdForUpdate(
            @Param("recurrenceId") UUID recurrenceId
    );

     Optional<RecurrenceEntity> findByIdAndUserIdAndStatus(UUID recurrenceId, UUID userId, RecurrenceStatus status);

    Optional<RecurrenceEntity> findByIdAndUserId(UUID recurrenceId, UUID userId);

    List<RecurrenceEntity> findAllByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r
    FROM RecurrenceEntity r
    WHERE r.id = :recurrenceId
      AND r.userId = :userId
      AND r.status = :status
""")
    Optional<RecurrenceEntity> findByIdAndUserIdAndStatusForUpdate(
            @Param("recurrenceId") UUID recurrenceId,
            @Param("userId") UUID userId,
            @Param("status") RecurrenceStatus status
    );
}
