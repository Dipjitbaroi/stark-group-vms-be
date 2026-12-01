package com.starkgroup.vms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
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
    private long expiredDriverLicensesCount;
    private long expiringSoonDriverLicensesCount;

    // Document statistics
    private long totalDocuments;
    private long expiredDocumentsCount;
    private long expiringSoonDocumentsCount;
    private long validDocumentsCount;
    private long permanentDocumentsCount;

    // Maintenance statistics
    private long totalMaintenanceJobs;
    private long completedMaintenanceCount;
    private long inProgressMaintenanceCount;
    private long scheduledMaintenanceCount;
    private BigDecimal totalMaintenanceCost = BigDecimal.ZERO;
    private BigDecimal averageMaintenanceCost = BigDecimal.ZERO;

    // Analytics & Chart series
    private List<MonthlyMaintenanceStat> monthlyMaintenanceStats = new ArrayList<>();
    private List<CategoryBreakdownItem> vehiclesByCompany = new ArrayList<>();
    private List<CategoryBreakdownItem> vehiclesByType = new ArrayList<>();
    private List<DocumentTypeBreakdownItem> documentsByType = new ArrayList<>();
    private List<VehicleCostStat> topMaintenanceVehicles = new ArrayList<>();
    private List<CategoryCostBreakdownItem> maintenanceByType = new ArrayList<>();

    // Actionable Tables
    private List<MaintenanceRecordResponse> recentMaintenance = new ArrayList<>();
    private List<VehicleDocumentResponse> urgentDocuments = new ArrayList<>();
    private List<DriverResponse> expiringDrivers = new ArrayList<>();

    public DashboardSummaryResponse() {
    }

    public static class MonthlyMaintenanceStat {
        private String monthKey;
        private String monthLabel;
        private long jobCount;
        private BigDecimal totalCost;
        private long completedCount;
        private long inProgressCount;
        private long scheduledCount;

        public MonthlyMaintenanceStat() {
        }

        public MonthlyMaintenanceStat(String monthKey, String monthLabel, long jobCount, BigDecimal totalCost,
                                      long completedCount, long inProgressCount, long scheduledCount) {
            this.monthKey = monthKey;
            this.monthLabel = monthLabel;
            this.jobCount = jobCount;
            this.totalCost = totalCost;
            this.completedCount = completedCount;
            this.inProgressCount = inProgressCount;
            this.scheduledCount = scheduledCount;
        }

        public String getMonthKey() { return monthKey; }
        public void setMonthKey(String monthKey) { this.monthKey = monthKey; }
        public String getMonthLabel() { return monthLabel; }
        public void setMonthLabel(String monthLabel) { this.monthLabel = monthLabel; }
        public long getJobCount() { return jobCount; }
        public void setJobCount(long jobCount) { this.jobCount = jobCount; }
        public BigDecimal getTotalCost() { return totalCost; }
        public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
        public long getCompletedCount() { return completedCount; }
        public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }
        public long getInProgressCount() { return inProgressCount; }
        public void setInProgressCount(long inProgressCount) { this.inProgressCount = inProgressCount; }
        public long getScheduledCount() { return scheduledCount; }
        public void setScheduledCount(long scheduledCount) { this.scheduledCount = scheduledCount; }
    }

    public static class CategoryBreakdownItem {
        private String label;
        private long total;
        private long active;
        private long maintenance;
        private long inactive;

        public CategoryBreakdownItem() {
        }

        public CategoryBreakdownItem(String label, long total, long active, long maintenance, long inactive) {
            this.label = label;
            this.total = total;
            this.active = active;
            this.maintenance = maintenance;
            this.inactive = inactive;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getActive() { return active; }
        public void setActive(long active) { this.active = active; }
        public long getMaintenance() { return maintenance; }
        public void setMaintenance(long maintenance) { this.maintenance = maintenance; }
        public long getInactive() { return inactive; }
        public void setInactive(long inactive) { this.inactive = inactive; }
    }

    public static class DocumentTypeBreakdownItem {
        private String documentType;
        private long total;
        private long valid;
        private long expiringSoon;
        private long expired;
        private long permanent;

        public DocumentTypeBreakdownItem() {
        }

        public DocumentTypeBreakdownItem(String documentType, long total, long valid, long expiringSoon,
                                         long expired, long permanent) {
            this.documentType = documentType;
            this.total = total;
            this.valid = valid;
            this.expiringSoon = expiringSoon;
            this.expired = expired;
            this.permanent = permanent;
        }

        public String getDocumentType() { return documentType; }
        public void setDocumentType(String documentType) { this.documentType = documentType; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getValid() { return valid; }
        public void setValid(long valid) { this.valid = valid; }
        public long getExpiringSoon() { return expiringSoon; }
        public void setExpiringSoon(long expiringSoon) { this.expiringSoon = expiringSoon; }
        public long getExpired() { return expired; }
        public void setExpired(long expired) { this.expired = expired; }
        public long getPermanent() { return permanent; }
        public void setPermanent(long permanent) { this.permanent = permanent; }
    }

    public static class VehicleCostStat {
        private Long vehicleId;
        private String vehicleNumber;
        private String brandModel;
        private String company;
        private long jobCount;
        private BigDecimal totalCost;

        public VehicleCostStat() {
        }

        public VehicleCostStat(Long vehicleId, String vehicleNumber, String brandModel, String company,
                               long jobCount, BigDecimal totalCost) {
            this.vehicleId = vehicleId;
            this.vehicleNumber = vehicleNumber;
            this.brandModel = brandModel;
            this.company = company;
            this.jobCount = jobCount;
            this.totalCost = totalCost;
        }

        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getVehicleNumber() { return vehicleNumber; }
        public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
        public String getBrandModel() { return brandModel; }
        public void setBrandModel(String brandModel) { this.brandModel = brandModel; }
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public long getJobCount() { return jobCount; }
        public void setJobCount(long jobCount) { this.jobCount = jobCount; }
        public BigDecimal getTotalCost() { return totalCost; }
        public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    }

    public static class CategoryCostBreakdownItem {
        private String label;
        private long count;
        private BigDecimal totalCost;

        public CategoryCostBreakdownItem() {
        }

        public CategoryCostBreakdownItem(String label, long count, BigDecimal totalCost) {
            this.label = label;
            this.count = count;
            this.totalCost = totalCost;
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
        public BigDecimal getTotalCost() { return totalCost; }
        public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    }

    public long getTotalVehicles() { return totalVehicles; }
    public void setTotalVehicles(long totalVehicles) { this.totalVehicles = totalVehicles; }
    public long getActiveVehicles() { return activeVehicles; }
    public void setActiveVehicles(long activeVehicles) { this.activeVehicles = activeVehicles; }
    public long getMaintenanceVehicles() { return maintenanceVehicles; }
    public void setMaintenanceVehicles(long maintenanceVehicles) { this.maintenanceVehicles = maintenanceVehicles; }
    public long getInactiveVehicles() { return inactiveVehicles; }
    public void setInactiveVehicles(long inactiveVehicles) { this.inactiveVehicles = inactiveVehicles; }

    public long getTotalDrivers() { return totalDrivers; }
    public void setTotalDrivers(long totalDrivers) { this.totalDrivers = totalDrivers; }
    public long getActiveDrivers() { return activeDrivers; }
    public void setActiveDrivers(long activeDrivers) { this.activeDrivers = activeDrivers; }
    public long getAssignedDrivers() { return assignedDrivers; }
    public void setAssignedDrivers(long assignedDrivers) { this.assignedDrivers = assignedDrivers; }
    public long getUnassignedDrivers() { return unassignedDrivers; }
    public void setUnassignedDrivers(long unassignedDrivers) { this.unassignedDrivers = unassignedDrivers; }
    public long getExpiredDriverLicensesCount() { return expiredDriverLicensesCount; }
    public void setExpiredDriverLicensesCount(long expiredDriverLicensesCount) { this.expiredDriverLicensesCount = expiredDriverLicensesCount; }
    public long getExpiringSoonDriverLicensesCount() { return expiringSoonDriverLicensesCount; }
    public void setExpiringSoonDriverLicensesCount(long expiringSoonDriverLicensesCount) { this.expiringSoonDriverLicensesCount = expiringSoonDriverLicensesCount; }

    public long getTotalDocuments() { return totalDocuments; }
    public void setTotalDocuments(long totalDocuments) { this.totalDocuments = totalDocuments; }
    public long getExpiredDocumentsCount() { return expiredDocumentsCount; }
    public void setExpiredDocumentsCount(long expiredDocumentsCount) { this.expiredDocumentsCount = expiredDocumentsCount; }
    public long getExpiringSoonDocumentsCount() { return expiringSoonDocumentsCount; }
    public void setExpiringSoonDocumentsCount(long expiringSoonDocumentsCount) { this.expiringSoonDocumentsCount = expiringSoonDocumentsCount; }
    public long getValidDocumentsCount() { return validDocumentsCount; }
    public void setValidDocumentsCount(long validDocumentsCount) { this.validDocumentsCount = validDocumentsCount; }
    public long getPermanentDocumentsCount() { return permanentDocumentsCount; }
    public void setPermanentDocumentsCount(long permanentDocumentsCount) { this.permanentDocumentsCount = permanentDocumentsCount; }

    public long getTotalMaintenanceJobs() { return totalMaintenanceJobs; }
    public void setTotalMaintenanceJobs(long totalMaintenanceJobs) { this.totalMaintenanceJobs = totalMaintenanceJobs; }
    public long getCompletedMaintenanceCount() { return completedMaintenanceCount; }
    public void setCompletedMaintenanceCount(long completedMaintenanceCount) { this.completedMaintenanceCount = completedMaintenanceCount; }
    public long getInProgressMaintenanceCount() { return inProgressMaintenanceCount; }
    public void setInProgressMaintenanceCount(long inProgressMaintenanceCount) { this.inProgressMaintenanceCount = inProgressMaintenanceCount; }
    public long getScheduledMaintenanceCount() { return scheduledMaintenanceCount; }
    public void setScheduledMaintenanceCount(long scheduledMaintenanceCount) { this.scheduledMaintenanceCount = scheduledMaintenanceCount; }
    public BigDecimal getTotalMaintenanceCost() { return totalMaintenanceCost; }
    public void setTotalMaintenanceCost(BigDecimal totalMaintenanceCost) { this.totalMaintenanceCost = totalMaintenanceCost; }
    public BigDecimal getAverageMaintenanceCost() { return averageMaintenanceCost; }
    public void setAverageMaintenanceCost(BigDecimal averageMaintenanceCost) { this.averageMaintenanceCost = averageMaintenanceCost; }

    public List<MonthlyMaintenanceStat> getMonthlyMaintenanceStats() { return monthlyMaintenanceStats; }
    public void setMonthlyMaintenanceStats(List<MonthlyMaintenanceStat> monthlyMaintenanceStats) { this.monthlyMaintenanceStats = monthlyMaintenanceStats; }
    public List<CategoryBreakdownItem> getVehiclesByCompany() { return vehiclesByCompany; }
    public void setVehiclesByCompany(List<CategoryBreakdownItem> vehiclesByCompany) { this.vehiclesByCompany = vehiclesByCompany; }
    public List<CategoryBreakdownItem> getVehiclesByType() { return vehiclesByType; }
    public void setVehiclesByType(List<CategoryBreakdownItem> vehiclesByType) { this.vehiclesByType = vehiclesByType; }
    public List<DocumentTypeBreakdownItem> getDocumentsByType() { return documentsByType; }
    public void setDocumentsByType(List<DocumentTypeBreakdownItem> documentsByType) { this.documentsByType = documentsByType; }
    public List<VehicleCostStat> getTopMaintenanceVehicles() { return topMaintenanceVehicles; }
    public void setTopMaintenanceVehicles(List<VehicleCostStat> topMaintenanceVehicles) { this.topMaintenanceVehicles = topMaintenanceVehicles; }
    public List<CategoryCostBreakdownItem> getMaintenanceByType() { return maintenanceByType; }
    public void setMaintenanceByType(List<CategoryCostBreakdownItem> maintenanceByType) { this.maintenanceByType = maintenanceByType; }

    public List<MaintenanceRecordResponse> getRecentMaintenance() { return recentMaintenance; }
    public void setRecentMaintenance(List<MaintenanceRecordResponse> recentMaintenance) { this.recentMaintenance = recentMaintenance; }
    public List<VehicleDocumentResponse> getUrgentDocuments() { return urgentDocuments; }
    public void setUrgentDocuments(List<VehicleDocumentResponse> urgentDocuments) { this.urgentDocuments = urgentDocuments; }
    public List<DriverResponse> getExpiringDrivers() { return expiringDrivers; }
    public void setExpiringDrivers(List<DriverResponse> expiringDrivers) { this.expiringDrivers = expiringDrivers; }
}
