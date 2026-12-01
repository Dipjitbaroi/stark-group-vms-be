package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.dto.DashboardSummaryResponse;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;

    public DashboardServiceImpl(VehicleRepository vehicleRepository,
                                DriverRepository driverRepository,
                                VehicleDocumentRepository documentRepository,
                                MaintenanceRecordRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Override
    public DashboardSummaryResponse getDashboardSummary() {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);

        // Vehicle statistics
        long totalVehicles = vehicleRepository.count();
        long activeVehicles = vehicleRepository.countByStatusIgnoreCase("Active")
                + vehicleRepository.countByStatusIgnoreCase("ACTIVE");
        long maintenanceVehicles = vehicleRepository.countByStatusIgnoreCase("Maintenance")
                + vehicleRepository.countByStatusIgnoreCase("MAINTENANCE");
        long inactiveVehicles = vehicleRepository.countByStatusIgnoreCase("Inactive")
                + vehicleRepository.countByStatusIgnoreCase("INACTIVE");

        summary.setTotalVehicles(totalVehicles);
        summary.setActiveVehicles(activeVehicles);
        summary.setMaintenanceVehicles(maintenanceVehicles);
        summary.setInactiveVehicles(inactiveVehicles);

        // Driver statistics
        long totalDrivers = driverRepository.count();
        long activeDrivers = driverRepository.countByStatusIgnoreCase("ACTIVE")
                + driverRepository.countByStatusIgnoreCase("Active");
        long assignedDrivers = vehicleRepository.countVehiclesWithDriver();
        long unassignedDrivers = Math.max(0, totalDrivers - assignedDrivers);

        summary.setTotalDrivers(totalDrivers);
        summary.setActiveDrivers(activeDrivers);
        summary.setAssignedDrivers(assignedDrivers);
        summary.setUnassignedDrivers(unassignedDrivers);

        // Document statistics
        long totalDocs = documentRepository.count();
        long expiredDocs = documentRepository.countByExpiryDateBefore(today);
        long expiringSoonDocs = documentRepository.countByExpiryDateBetween(today, in30Days);
        long validDocs = documentRepository.countValidDocuments(in30Days);

        summary.setTotalDocuments(totalDocs);
        summary.setExpiredDocumentsCount(expiredDocs);
        summary.setExpiringSoonDocumentsCount(expiringSoonDocs);
        summary.setValidDocumentsCount(validDocs);

        // Maintenance statistics
        long totalJobs = maintenanceRepository.count();
        long completedJobs = maintenanceRepository.countByStatusIgnoreCase("COMPLETED");
        long inProgressJobs = maintenanceRepository.countByStatusIgnoreCase("IN_PROGRESS");
        long scheduledJobs = maintenanceRepository.countByStatusIgnoreCase("SCHEDULED");

        summary.setTotalMaintenanceJobs(totalJobs);
        summary.setCompletedMaintenanceCount(completedJobs);
        summary.setInProgressMaintenanceCount(inProgressJobs);
        summary.setScheduledMaintenanceCount(scheduledJobs);
        summary.setTotalMaintenanceCost(maintenanceRepository.sumTotalCost());

        // Recent maintenance
        List<MaintenanceRecordResponse> recentMaintenance = maintenanceRepository.findTop10ByOrderByServiceDateDesc().stream()
                .limit(6)
                .map(MaintenanceRecordResponse::fromEntity)
                .toList();
        summary.setRecentMaintenance(recentMaintenance);

        // Urgent documents (expired or expiring in next 30 days)
        List<VehicleDocumentResponse> urgentDocs = documentRepository.findUrgentExpiringDocuments(in30Days).stream()
                .limit(6)
                .map(VehicleDocumentResponse::fromEntity)
                .toList();
        summary.setUrgentDocuments(urgentDocs);

        return summary;
    }
}
