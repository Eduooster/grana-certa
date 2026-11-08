package com.granacerta.modules.goal.application.usecase;


import com.granacerta.modules.goal.domain.entity.Goal;
import com.granacerta.modules.goal.domain.repository.GoalRepository;
import com.granacerta.modules.transaction.domain.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class GetGoalProgressUseCase {

    private final GoalRepository goalRepository;
    private final TransactionRepository transactionRepository;//verificar se coloco algum contrato.

    public GetGoalProgressUseCase(GoalRepository goalRepository, TransactionRepository transactionRepository) {
        this.goalRepository = goalRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public GoalProgressResult execute(UUID userId, UUID goalId) {

        Goal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Goal not found")
                );

        BigDecimal spentAmount =
                transactionRepository.sumExpensesByCategoryAndPeriod(
                        userId,
                        goal.getCategoryId(),
                        goal.getStartDate(),
                        goal.getEndDate()
                );

        BigDecimal remainingAmount =
                goal.getLimitAmount().subtract(spentAmount);

        BigDecimal percentageUsed = spentAmount
                .multiply(BigDecimal.valueOf(100))
                .divide(goal.getLimitAmount(), 2, RoundingMode.HALF_UP);

        return new GoalProgressResult(
                goal.getId(),
                goal.getCategoryId(),
                goal.getLimitAmount(),
                spentAmount,
                remainingAmount,
                percentageUsed
        );
    }
}