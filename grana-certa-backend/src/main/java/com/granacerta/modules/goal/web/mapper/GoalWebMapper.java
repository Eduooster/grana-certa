package com.granacerta.modules.goal.web.mapper;


import com.granacerta.modules.goal.application.usecase.CreateGoalCommand;
import com.granacerta.modules.goal.application.usecase.CreateGoalResult;
import com.granacerta.modules.goal.application.usecase.GoalProgressResult;
import com.granacerta.modules.goal.web.dto.CreateGoalRequest;
import com.granacerta.modules.goal.web.dto.GoalProgressResponse;
import com.granacerta.modules.goal.web.dto.GoalResponse;
import jakarta.validation.Valid;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface GoalWebMapper {


    CreateGoalCommand toCommand(UUID userId, CreateGoalRequest request);

    GoalResponse toResponse(CreateGoalResult result);

    GoalProgressResponse toProgressResponse(GoalProgressResult result);
}
