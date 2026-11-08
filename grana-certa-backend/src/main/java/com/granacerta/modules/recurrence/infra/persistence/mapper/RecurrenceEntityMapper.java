package com.granacerta.modules.recurrence.infra.persistence.mapper;

import com.granacerta.modules.recurrence.domain.entity.Recurrence;
import com.granacerta.modules.recurrence.infra.persistence.entity.RecurrenceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ObjectFactory;

@Mapper(componentModel = "spring")
public interface RecurrenceEntityMapper {
    @ObjectFactory
    default Recurrence instantiate(RecurrenceEntity entity) {
        return new Recurrence(entity.getIdempotencyKey(), entity.getCreationMode());
    }

    Recurrence toDomain(RecurrenceEntity recurrenceEntity);
    RecurrenceEntity toEntity(Recurrence recurrence);
}
