package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.DashboardResponse;
import com.taskflow.taskflowbackend.service.DashboardService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    // =========================================================
    // ADMIN DASHBOARD
    // =========================================================

    @GetMapping
    public DashboardResponse getDashboard(
            Authentication authentication) {

        return dashboardService.getDashboardData(
                authentication.getName()
        );
    }
}