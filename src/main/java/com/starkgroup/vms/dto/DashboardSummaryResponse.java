package com.starkgroup.vms.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardSummaryResponse {

    // Vehicle statistics
    private long totalVehicles;
    private long activeVehicles;
    private long maintenanceVehicles;
    private long inactiveVehicles;

    // Driver statistics
    private long totalDrivers;
    private long activeDrivers;
    private long assignedDrivers;
    private long unassignedDrivers;

    // Document statistics
    private long totalDocuments;
    private long expiredDocumentsCount;
    private long expiringSoonDocumentsCount;
    private long validDocumentsCount;

    // Maintenance statistics
    private long totalMaintenanceJobs;
    private long completedMaintenanceCount;
    private long inProgressMaintenanceCount;
    private long scheduledMaintenanceCount;
    private BigDecimal totalMaintenanceCost;

    // Recent activity
    private List<MaintenanceRecordResponse> recentMaintenance;
    private List<VehicleDocumentResponse> urgentDocuments;

    public DashboardSummaryResponse() {
    }

    public long getTotalVehicles() {
        return totalVehicles;
    }

    public void setTotalVehicles(long totalVehicles) {
        this.totalVehicles = totalVehicles;
    }

    public long getActiveVehicles() {
        return activeVehicles;
    }

    public void setActiveVehicles(long activeVehicles) {
        this.activeVehicles = activeVehicles;
    }

    public long getMaintenanceVehicles() {
        return maintenanceVehicles;
    }

    public void setMaintenanceVehicles(long maintenanceVehicles) {
        this.maintenanceVehicles = maintenanceVehicles;
    }

    public long getInactiveVehicles() {
        return inactiveVehicles;
    }

    public void setInactiveVehicles(long inactiveVehicles) {
        this.inactiveVehicles = inactiveVehicles;
    }

    public long getTotalDrivers() {
        return totalDrivers;
    }

    public void setTotalDrivers(long totalDrivers) {
        this.totalDrivers = totalDrivers;
    }

    public long getActiveDrivers() {
        return activeDrivers;
    }

    public void setActiveDrivers(long activeDrivers) {
        this.activeDrivers = activeDrivers;
    }

    public long getAssignedDrivers() {
        return assignedDrivers;
    }

    public void setAssignedDrivers(long assignedDrivers) {
        this.assignedDrivers = assignedDrivers;
    }

    public long getUnassignedDrivers() {
        return unassignedDrivers;
    }

    public void setUnassignedDrivers(long unassignedDrivers) {
        this.unassignedDrivers = unassignedDrivers;
    }

    public long getTotalDocuments() {
        return totalDocuments;
    }

    public void setTotalDocuments(long totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public long getExpiredDocumentsCount() {
        return expiredDocumentsCount;
    }

    public void setExpiredDocumentsCount(long expiredDocumentsCount) {
        this.expiredDocumentsCount = expiredDocumentsCount;
    }

    public long getExpiringSoonDocumentsCount() {
        return expiringSoonDocumentsCount;
    }

    public void setExpiringSoonDocumentsCount(long expiringSoonDocumentsCount) {
        this.expiringSoonDocumentsCount = expiringSoonDocumentsCount;
    }

    public long getValidDocumentsCount() {
        return validDocumentsCount;
    }

    public void setValidDocumentsCount(long validDocumentsCount) {
        this.validDocumentsCount = validDocumentsCount;
    }

    public long getTotalMaintenanceJobs() {
        return totalMaintenanceJobs;
    }

    public void setTotalMaintenanceJobs(long totalMaintenanceJobs) {
        this.totalMaintenanceJobs = totalMaintenanceJobs;
    }

    public long getCompletedMaintenanceCount() {
        return completedMaintenanceCount;
    }

    public void setCompletedMaintenanceCount(long completedMaintenanceCount) {
        this.completedMaintenanceCount = completedMaintenanceCount;
    }

    public long getInProgressMaintenanceCount() {
        return inProgressMaintenanceCount;
    }

    public void setInProgressMaintenanceCount(long inProgressMaintenanceCount) {
        this.inProgressMaintenanceCount = inProgressMaintenanceCount;
    }

    public long getScheduledMaintenanceCount() {
        return scheduledMaintenanceCount;
    }

    public void setScheduledMaintenanceCount(long scheduledMaintenanceCount) {
        this.scheduledMaintenanceCount = scheduledMaintenanceCount;
    }

    public BigDecimal getTotalMaintenanceCost() {
        return totalMaintenanceCost;
    }

    public void setTotalMaintenanceCost(BigDecimal totalMaintenanceCost) {
        this.totalMaintenanceCost = totalMaintenanceCost;
    }

    public List<MaintenanceRecordResponse> getRecentMaintenance() {
        return recentMaintenance;
    }

    public void setRecentMaintenance(List<MaintenanceRecordResponse> recentMaintenance) {
        this.recentMaintenance = recentMaintenance;
    }

    public List<VehicleDocumentResponse> getUrgentDocuments() {
        return urgentDocuments;
    }

    public void setUrgentDocuments(List<VehicleDocumentResponse> urgentDocuments) {
        this.urgentDocuments = urgentDocuments;
    }
}
