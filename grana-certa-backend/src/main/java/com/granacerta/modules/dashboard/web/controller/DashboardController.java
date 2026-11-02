package com.granacerta.modules.dashboard.web.controller;

import com.granacerta.modules.dashboard.application.usecase.DashboardResult;
import com.granacerta.modules.dashboard.application.usecase.GetDashboardUseCase;
import com.granacerta.modules.dashboard.web.dto.DashboardResponse;
import com.granacerta.modules.dashboard.web.mapper.DashboardWebMapper;
import com.granacerta.security.userDetails.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final GetDashboardUseCase getDashboardUseCase;
    private final DashboardWebMapper dashboardWebMapper;

    public DashboardController(
            GetDashboardUseCase getDashboardUseCase,
            DashboardWebMapper dashboardWebMapper
    ) {
        this.getDashboardUseCase = getDashboardUseCase;
        this.dashboardWebMapper = dashboardWebMapper;
    }

    @GetMapping
    public DashboardResponse getDashboard(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        DashboardResult result =
                getDashboardUseCase.execute(userDetails.getUserId());

        return dashboardWebMapper.toResponse(result);
    }
}