package com.granacerta.modules.goal.infra.persistence.adapter;

import com.granacerta.modules.goal.domain.entity.Goal;
import com.granacerta.modules.goal.domain.enums.GoalStatus;
import com.granacerta.modules.goal.domain.repository.GoalRepository;
import com.granacerta.modules.goal.infra.persistence.mapper.GoalEntityMapper;
import com.granacerta.modules.goal.infra.persistence.repository.JpaGoalRepository;
import com.granacerta.modules.invoice.infra.persistence.repository.JpaInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GoalRepositoryImpl implements GoalRepository{

    private final GoalEntityMapper goalEntityMapper;
    private final JpaInvoiceRepository jpaInvoiceRepository;
    private final JpaGoalRepository jpaGoalRepository;

    @Override
    public boolean existsOverlappingGoal(
            UUID userId,
            UUID categoryId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return jpaGoalRepository.existsOverlappingGoal(
                userId,
                categoryId,
                startDate,
                endDate,
                GoalStatus.ACTIVE
        );
    }

    @Override
    public Goal save(Goal goal) {


        return goalEntityMapper.toDomain(jpaGoalRepository.save(goalEntityMapper.toEntity(goal)));
    }

    @Override
    public Optional<Goal> findByIdAndUserId(UUID goalId, UUID userId) {
        return jpaGoalRepository.findByIdAndUserId(goalId, userId).map(goalEntityMapper::toDomain);

    }

    @Override
    public List<Goal> findAllByUserId(UUID userId) {
        return jpaGoalRepository.findAllByUserId(userId)
                .stream().map(goalEntityMapper::toDomain)

                .toList();
    }
}
