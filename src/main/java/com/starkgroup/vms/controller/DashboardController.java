package com.starkgroup.vms.controller;

import com.starkgroup.vms.dto.DashboardSummaryResponse;
import com.starkgroup.vms.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            @RequestParam(defaultValue = "6") int months) {
        if (months == 6) {
            return ResponseEntity.ok(dashboardService.getDashboardSummary());
        }
        int boundedMonths = Math.max(1, Math.min(24, months));
        return ResponseEntity.ok(dashboardService.getDashboardSummary(boundedMonths));
    }
}
