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
                .andExpect(jsonPath("$.expiredDocumentsCount", is(2)))
                .andExpect(jsonPath("$.expiringSoonDocumentsCount", is(4)));
    }
}
