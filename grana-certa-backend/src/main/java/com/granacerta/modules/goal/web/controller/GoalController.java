package com.granacerta.modules.goal.web.controller;

import com.granacerta.modules.goal.application.usecase.*;
import com.granacerta.modules.goal.web.dto.CreateGoalRequest;
import com.granacerta.modules.goal.web.dto.GoalProgressResponse;
import com.granacerta.modules.goal.web.dto.GoalResponse;
import com.granacerta.modules.goal.web.mapper.GoalWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/goals")
@RequiredArgsConstructor
public class GoalController {

    private final CreateGoalUseCase createGoalUseCase;
    private final GetGoalProgressUseCase getGoalProgressUseCase;
    private final ListGoalsUseCase listGoalsUseCase;
    private final GoalWebMapper goalWebMapper;

    @PostMapping
    public ResponseEntity<GoalResponse> createGoal(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateGoalRequest request
    ) {
        UUID userId = userDetails.getUserId();

        CreateGoalCommand command = goalWebMapper.toCommand(userId, request);

        CreateGoalResult result = createGoalUseCase.execute(command);

        GoalResponse response = goalWebMapper.toResponse(result);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/{goalId}/progress")
    public ResponseEntity<GoalProgressResponse> getGoalProgress(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID goalId
    ) {
        GoalProgressResult result = getGoalProgressUseCase.execute(
                userDetails.getUserId(),
                goalId
        );

        GoalProgressResponse response = goalWebMapper.toProgressResponse(result);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/progress")
    public ResponseEntity<List<GoalProgressResponse>> listGoalsProgress(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<GoalProgressResult> results =
                listGoalsUseCase.execute(
                        userDetails.getUserId()
                );

        List<GoalProgressResponse> response = results.stream()
                .map(goalWebMapper::toProgressResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

}
