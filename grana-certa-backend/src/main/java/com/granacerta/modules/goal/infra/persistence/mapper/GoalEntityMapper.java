package com.granacerta.modules.goal.infra.persistence.mapper;

import com.granacerta.modules.goal.domain.entity.Goal;
import com.granacerta.modules.goal.infra.persistence.entity.GoalEntity;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface GoalEntityMapper {

    Goal toDomain(GoalEntity entity);
    GoalEntity toEntity(Goal domain);
}
