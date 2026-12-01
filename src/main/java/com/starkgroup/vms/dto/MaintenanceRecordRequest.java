package com.starkgroup.vms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MaintenanceRecordRequest {

    @NotNull(message = "Service date is required")
    private LocalDate serviceDate;

    @NotBlank(message = "Maintenance type is required")
    private String maintenanceType; // Scheduled Service, Engine Repair, Oil Change, Brake Replacement, Tire Replacement, Inspection, Accident Repair

    @NotNull(message = "Cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Cost cannot be negative")
    private BigDecimal cost;

    @NotBlank(message = "Workshop or vendor is required")
    private String workshopVendor;

    private String notes;

    private String status; // SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED

    public MaintenanceRecordRequest() {
    }

    public MaintenanceRecordRequest(LocalDate serviceDate, String maintenanceType, BigDecimal cost,
                                    String workshopVendor, String notes, String status) {
        this.serviceDate = serviceDate;
        this.maintenanceType = maintenanceType;
        this.cost = cost;
        this.workshopVendor = workshopVendor;
        this.notes = notes;
        this.status = status;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getMaintenanceType() {
        return maintenanceType;
    }

    public void setMaintenanceType(String maintenanceType) {
        this.maintenanceType = maintenanceType;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getWorkshopVendor() {
        return workshopVendor;
    }

    public void setWorkshopVendor(String workshopVendor) {
        this.workshopVendor = workshopVendor;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
