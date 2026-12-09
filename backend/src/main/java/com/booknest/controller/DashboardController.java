package com.booknest.controller;

import com.booknest.dto.response.DashboardSummaryDTO;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummaryDTO getSummary(@AuthenticationPrincipal CustomUserDetails principal) {
        return dashboardService.getSummary(principal.getId());
    }
}
