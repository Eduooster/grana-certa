package com.granacerta.modules.transfer.infra.persistence.repository;

import com.granacerta.modules.transfer.infra.persistence.entity.TransferEntity;
import jakarta.persistence.LockModeType;
import org.mapstruct.Mapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;


public interface TransferJpaRepository extends JpaRepository<TransferEntity, UUID> {
    Optional<TransferEntity
            > findByIdAndUserIdAndActiveTrue(UUID tranferId, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT t
    FROM TransferEntity t
    WHERE t.id = :transferId
      AND t.userId = :userId
      AND t.isActive = true
    """)
    Optional<TransferEntity> findByIdAndUserIdAndActiveTrueForUpdate(
            @Param("transferId") UUID transferId,
            @Param("userId") UUID userId
    );
}
