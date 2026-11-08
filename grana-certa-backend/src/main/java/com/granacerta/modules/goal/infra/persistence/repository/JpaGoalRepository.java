package com.granacerta.modules.goal.infra.persistence.repository;

import com.granacerta.modules.goal.domain.enums.GoalStatus;
import com.granacerta.modules.goal.infra.persistence.entity.GoalEntity;
import com.granacerta.modules.transaction.domain.enums.TransactionPurpose;
import com.granacerta.modules.transaction.domain.enums.TransactionStatus;
import com.granacerta.modules.transaction.domain.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaGoalRepository extends JpaRepository<GoalEntity, UUID> {

    @Query("""
    SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END
    FROM GoalEntity g
    WHERE g.userId = :userId
      AND g.categoryId = :categoryId
      AND g.status = :status
      AND g.startDate <= :endDate
      AND g.endDate >= :startDate
    """)
    boolean existsOverlappingGoal(
            @Param("userId") UUID userId,
            @Param("categoryId") UUID categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") GoalStatus status
    );

    @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM TransactionEntity t
    WHERE t.userId = :userId
      AND t.categoryId = :categoryId
      AND t.type = :type
      AND t.status = :status
      AND t.purpose = :purpose
      AND t.active = true
      AND t.transferId IS NULL
      AND t.transactionDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal sumExpensesByCategoryAndPeriod(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType type,
            TransactionStatus status,
            TransactionPurpose purpose
    );

    Optional<GoalEntity> findByIdAndUserId(UUID goalId, UUID userId);

    List<GoalEntity> findAllByUserId(UUID userId);
}
