package com.starkgroup.vms.controller;

import com.starkgroup.vms.dto.DashboardSummaryResponse;
import com.starkgroup.vms.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController).build();
    }

    @Test
    @DisplayName("GET /api/dashboard/summary returns full KPI summary metrics")
    void getDashboardSummary_Returns200AndStats() throws Exception {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();
        summary.setTotalVehicles(15);
        summary.setActiveVehicles(10);
        summary.setMaintenanceVehicles(3);
        summary.setInactiveVehicles(2);
        summary.setTotalDrivers(12);
        summary.setActiveDrivers(10);
        summary.setAssignedDrivers(8);
        summary.setTotalDocuments(25);
        summary.setExpiredDocumentsCount(2);
        summary.setExpiringSoonDocumentsCount(4);
        summary.setValidDocumentsCount(19);
        summary.setTotalMaintenanceJobs(8);
        summary.setTotalMaintenanceCost(new BigDecimal("7850.00"));
        summary.setAverageMaintenanceCost(new BigDecimal("981.25"));
        summary.setPermanentDocumentsCount(5);
        summary.setMonthlyMaintenanceStats(List.of(
                new DashboardSummaryResponse.MonthlyMaintenanceStat("2026-11", "Nov 26", 3, new BigDecimal("3200.00"), 2, 1, 0)
        ));
        summary.setVehiclesByCompany(List.of(
                new DashboardSummaryResponse.CategoryBreakdownItem("Stark Logistics", 8, 6, 1, 1)
        ));
        summary.setRecentMaintenance(List.of());
        summary.setUrgentDocuments(List.of());

        when(dashboardService.getDashboardSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles", is(15)))
                .andExpect(jsonPath("$.activeVehicles", is(10)))
                .andExpect(jsonPath("$.maintenanceVehicles", is(3)))
                .andExpect(jsonPath("$.totalDrivers", is(12)))
                .andExpect(jsonPath("$.totalDocuments", is(25)))
                .andExpect(jsonPath("$.permanentDocumentsCount", is(5)))
                .andExpect(jsonPath("$.expiredDocumentsCount", is(2)))
                .andExpect(jsonPath("$.expiringSoonDocumentsCount", is(4)))
                .andExpect(jsonPath("$.monthlyMaintenanceStats[0].monthLabel", is("Nov 26")))
                .andExpect(jsonPath("$.vehiclesByCompany[0].label", is("Stark Logistics")));
    }

    @Test
    @DisplayName("GET /api/dashboard/summary?months=12 passes custom month window to service")
    void getDashboardSummary_WithMonthsParam_CallsParameterizedService() throws Exception {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();
        summary.setTotalVehicles(5);
        when(dashboardService.getDashboardSummary(12)).thenReturn(summary);

        mockMvc.perform(get("/api/dashboard/summary").param("months", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehicles", is(5)));
    }
}
