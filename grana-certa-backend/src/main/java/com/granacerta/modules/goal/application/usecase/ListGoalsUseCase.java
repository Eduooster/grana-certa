package com.granacerta.modules.goal.application.usecase;


import com.granacerta.modules.goal.domain.repository.GoalRepository;

import java.util.List;
import java.util.UUID;

public class ListGoalsUseCase {

    private final GoalRepository goalRepository;
    private final GetGoalProgressUseCase getGoalProgressUseCase;//verificar se extrai para um service reutilizavel

    public ListGoalsUseCase(GoalRepository goalRepository, GetGoalProgressUseCase getGoalProgressUseCase) {
        this.goalRepository = goalRepository;
        this.getGoalProgressUseCase = getGoalProgressUseCase;
    }

    public List<GoalProgressResult> execute(UUID userId) {
        return goalRepository.findAllByUserId(userId)
                .stream()
                .map(goal -> getGoalProgressUseCase.execute(
                        userId,
                        goal.getId()
                ))
                .toList();
    }
}
