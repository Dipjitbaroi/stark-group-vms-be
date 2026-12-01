package com.starkgroup.vms.dto;

import java.math.BigDecimal;

public record MaintenanceSummaryResponse(
        long totalJobs,
        long completedJobs,
        long inProgressJobs,
        long scheduledJobs,
        BigDecimal totalCost
) {
}
