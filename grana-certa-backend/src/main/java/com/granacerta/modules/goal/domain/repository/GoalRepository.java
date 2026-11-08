package com.granacerta.modules.goal.domain.repository;

import com.granacerta.modules.goal.domain.entity.Goal;
import org.springframework.stereotype.Repository;


import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GoalRepository {
    boolean existsOverlappingGoal(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate
    );

    Goal save(Goal goal);

    Optional<Goal> findByIdAndUserId(UUID goalId, UUID userId);

    List<Goal> findAllByUserId(UUID userId)     ;
}
