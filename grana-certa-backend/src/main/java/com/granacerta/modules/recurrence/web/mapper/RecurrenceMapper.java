package com.granacerta.modules.recurrence.web.mapper;

import com.granacerta.modules.recurrence.application.usecase.create.CreateRecurrenceCommand;
import com.granacerta.modules.recurrence.application.usecase.list.RecurrenceResult;
import com.granacerta.modules.recurrence.web.dto.CreateRecurrenceRequest;
import com.granacerta.modules.recurrence.web.dto.RecurrenceResponse;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RecurrenceMapper {
    CreateRecurrenceCommand toCommand(UUID userId, CreateRecurrenceRequest request);

    List<RecurrenceResponse> toResponse(List<RecurrenceResult> recurrenceResults);
}
