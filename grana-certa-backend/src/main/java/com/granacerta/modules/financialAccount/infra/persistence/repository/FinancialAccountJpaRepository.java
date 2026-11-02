package com.granacerta.modules.financialAccount.infra.persistence.repository;

import com.granacerta.modules.financialAccount.domain.entity.FinancialAccount;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountStatus;
import com.granacerta.modules.financialAccount.domain.enums.FinancialAccountType;
import com.granacerta.modules.financialAccount.infra.persistence.entity.FinancialAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FinancialAccountJpaRepository extends JpaRepository<FinancialAccountEntity, UUID> {
    Optional<FinancialAccountEntity
                > findByIdAndUserIdAndStatus(UUID accountId, UUID userId, FinancialAccountStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT account FROM FinancialAccountEntity account WHERE account.id = :accountId AND account.userId = :userId AND account.status = :status")
    Optional<FinancialAccountEntity> findByIdAndUserIdAndStatusForUpdate(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId,
            @Param("status") FinancialAccountStatus status
    );

    List<FinancialAccountEntity> findAllByConnectionId(UUID connectionId);

    Optional<FinancialAccountEntity> findByExternalId(String externalId);

    List<FinancialAccountEntity> findAllByConnectionIdAndType(UUID connectionId, FinancialAccountType financialAccountType);

    List<FinancialAccountEntity> findAllByUserIdOrderByNameAsc(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT a
    FROM FinancialAccountEntity a
    WHERE a.id = :accountId
      AND a.userId = :userId
    """)
    Optional<FinancialAccountEntity> findByIdAndUserIdForUpdate(
            @Param("accountId") UUID accountId,
            @Param("userId") UUID userId
    );
}
