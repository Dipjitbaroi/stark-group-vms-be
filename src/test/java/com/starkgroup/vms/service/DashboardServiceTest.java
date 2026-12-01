package com.starkgroup.vms.service;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.MaintenanceRecord;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.dto.DashboardSummaryResponse;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private VehicleDocumentRepository documentRepository;
    @Mock
    private MaintenanceRecordRepository maintenanceRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    @DisplayName("getDashboardSummary computes exact KPIs, charts breakdowns, and monthly trends without double counting")
    void getDashboardSummary_ComputesExactMetricsAndBreakdowns() {
        Driver d1 = new Driver(1L, "James Rhodes", "DL-1", LocalDate.now().plusDays(10), "555-0101", "d1@test.com", "ACTIVE");
        Driver d2 = new Driver(2L, "Sam Wilson", "DL-2", LocalDate.now().minusDays(3), "555-0102", "d2@test.com", "ACTIVE");

        Vehicle v1 = new Vehicle(10L, "STK-01", "Stark Logistics", "Heavy Truck", "Volvo", "FH16", "Active", d1);
        Vehicle v2 = new Vehicle(11L, "STK-02", "Stark Logistics", "Cargo Van", "Mercedes", "Sprinter", "Maintenance", null);
        Vehicle v3 = new Vehicle(12L, "STK-03", "Apex Corp", "SUV", "Toyota", "Land Cruiser", "Inactive", null);

        LocalDate today = LocalDate.now();
        VehicleDocument docValid = new VehicleDocument(v1, "INSURANCE", "INS-1", "url1", null, today.minusMonths(1), today.plusDays(90), null);
        VehicleDocument docExpiring = new VehicleDocument(v1, "TAX_TOKEN", "TAX-1", "url2", null, today.minusMonths(11), today.plusDays(12), null);
        VehicleDocument docExpired = new VehicleDocument(v2, "FITNESS_CERTIFICATE", "FIT-1", "url3", null, today.minusYears(1), today.minusDays(4), null);
        VehicleDocument docPermanent = new VehicleDocument(v3, "REGISTRATION", "REG-1", "url4", null, today.minusYears(2), null, null);

        MaintenanceRecord m1 = new MaintenanceRecord(v1, today, "Engine Repair", new BigDecimal("1500.00"), "Apex Auto", "Done", "COMPLETED");
        MaintenanceRecord m2 = new MaintenanceRecord(v2, today.minusMonths(1), "Scheduled Service", new BigDecimal("500.00"), "City Care", "Wait", "IN_PROGRESS");

        when(vehicleRepository.findAllWithDriver()).thenReturn(List.of(v1, v2, v3));
        when(driverRepository.findAll()).thenReturn(List.of(d1, d2));
        when(documentRepository.findAllWithVehicle()).thenReturn(List.of(docValid, docExpiring, docExpired, docPermanent));
        when(maintenanceRepository.findAllWithVehicleOrderByServiceDateDesc()).thenReturn(List.of(m1, m2));

        DashboardSummaryResponse summary = dashboardService.getDashboardSummary(6);

        assertEquals(3, summary.getTotalVehicles());
        assertEquals(1, summary.getActiveVehicles());
        assertEquals(1, summary.getMaintenanceVehicles());
        assertEquals(1, summary.getInactiveVehicles());

        assertEquals(2, summary.getTotalDrivers());
        assertEquals(1, summary.getAssignedDrivers());
        assertEquals(1, summary.getUnassignedDrivers());
        assertEquals(1, summary.getExpiredDriverLicensesCount());
        assertEquals(1, summary.getExpiringSoonDriverLicensesCount());

        assertEquals(4, summary.getTotalDocuments());
        assertEquals(1, summary.getValidDocumentsCount());
        assertEquals(1, summary.getExpiringSoonDocumentsCount());
        assertEquals(1, summary.getExpiredDocumentsCount());
        assertEquals(1, summary.getPermanentDocumentsCount());

        assertEquals(2, summary.getTotalMaintenanceJobs());
        assertEquals(1, summary.getCompletedMaintenanceCount());
        assertEquals(1, summary.getInProgressMaintenanceCount());
        assertEquals(new BigDecimal("2000.00"), summary.getTotalMaintenanceCost());
        assertEquals(new BigDecimal("1000.00"), summary.getAverageMaintenanceCost());

        assertEquals(6, summary.getMonthlyMaintenanceStats().size());
        assertEquals(2, summary.getVehiclesByCompany().size());
        assertEquals(4, summary.getDocumentsByType().size());
        assertEquals(2, summary.getTopMaintenanceVehicles().size());
        assertEquals(2, summary.getUrgentDocuments().size());
        assertEquals(2, summary.getExpiringDrivers().size());
    }
}
