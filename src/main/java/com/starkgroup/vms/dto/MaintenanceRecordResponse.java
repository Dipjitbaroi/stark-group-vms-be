package com.starkgroup.vms.dto;

import com.starkgroup.vms.domain.MaintenanceRecord;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MaintenanceRecordResponse {

    private Long id;
    private Long vehicleId;
    private String vehicleNumber;
    private LocalDate serviceDate;
    private String maintenanceType;
    private BigDecimal cost;
    private String workshopVendor;
    private String notes;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MaintenanceRecordResponse() {
    }

    public MaintenanceRecordResponse(Long id, Long vehicleId, String vehicleNumber, LocalDate serviceDate,
                                     String maintenanceType, BigDecimal cost, String workshopVendor,
                                     String notes, String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.vehicleNumber = vehicleNumber;
        this.serviceDate = serviceDate;
        this.maintenanceType = maintenanceType;
        this.cost = cost;
        this.workshopVendor = workshopVendor;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MaintenanceRecordResponse fromEntity(MaintenanceRecord record) {
        if (record == null) return null;
        return new MaintenanceRecordResponse(
                record.getId(),
                record.getVehicle() != null ? record.getVehicle().getId() : null,
                record.getVehicle() != null ? record.getVehicle().getVehicleNumber() : null,
                record.getServiceDate(),
                record.getMaintenanceType(),
                record.getCost(),
                record.getWorkshopVendor(),
                record.getNotes(),
                record.getStatus(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
