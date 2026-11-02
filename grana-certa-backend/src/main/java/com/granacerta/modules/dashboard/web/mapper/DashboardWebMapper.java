package com.granacerta.modules.dashboard.web.mapper;

import com.granacerta.modules.dashboard.application.usecase.DashboardResult;
import com.granacerta.modules.dashboard.web.dto.DashboardResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DashboardWebMapper {

    DashboardResponse toResponse(DashboardResult result);
}