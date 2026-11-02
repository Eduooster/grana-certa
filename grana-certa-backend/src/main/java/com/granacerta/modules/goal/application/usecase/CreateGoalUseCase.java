package com.granacerta.modules.goal.application.usecase;


import com.granacerta.modules.category.domain.entity.Category;
import com.granacerta.modules.category.domain.enums.CategoryStatus;
import com.granacerta.modules.category.domain.repository.CategoryRepository;
import com.granacerta.modules.goal.domain.entity.Goal;
import com.granacerta.modules.goal.domain.repository.GoalRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateGoalUseCase {

    private final GoalRepository goalRepository;
    private final CategoryRepository categoryRepository;

    public CreateGoalUseCase(GoalRepository goalRepository, CategoryRepository categoryRepository) {
        this.goalRepository = goalRepository;
        this.categoryRepository = categoryRepository;
    }


    @Transactional
    public CreateGoalResult execute(CreateGoalCommand command) {


        Category category = categoryRepository
                .findAvailableCategoryById(command.categoryId(), command.userId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found")
                );


        boolean overlapping = goalRepository.existsOverlappingGoal(
                command.userId(),
                category.getId(),
                command.startDate(),
                command.endDate()
        );

        if (overlapping) {
            throw new IllegalStateException(
                    "An active goal already exists for this category and period"
            );
        }


        Goal goal = Goal.create(
                command.userId(),
                category.getId(),
                command.limitAmount(),
                command.startDate(),
                command.endDate()
        );


        Goal savedGoal = goalRepository.save(goal);

        return toCreateResult(savedGoal);
    }

    public CreateGoalResult toCreateResult(Goal goal) {
        return new CreateGoalResult(
                goal.getId(),
                goal.getCategoryId(),
                goal.getLimitAmount(),
                goal.getStartDate(),
                goal.getEndDate(),
                goal.getStatus()
        );
    }
}
