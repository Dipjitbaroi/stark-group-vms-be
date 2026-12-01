package com.starkgroup.vms.service;

import com.starkgroup.vms.dto.DashboardSummaryResponse;

public interface DashboardService {

    DashboardSummaryResponse getDashboardSummary();

    DashboardSummaryResponse getDashboardSummary(int months);
}
