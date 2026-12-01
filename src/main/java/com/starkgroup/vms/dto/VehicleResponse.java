package com.starkgroup.vms.dto;

import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;

import java.time.LocalDateTime;
import java.util.List;

public class VehicleResponse {

    private Long id;
    private String vehicleNumber;
    private String company;
    private String type;
    private String brand;
    private String model;
    private String status;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String driverLicenseNumber;
    private int documentCount;
    private int maintenanceCount;
    private String overallDocumentStatus; // VALID, EXPIRING_SOON, EXPIRED, NO_DOCUMENTS
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VehicleResponse() {
    }

    public VehicleResponse(Long id, String vehicleNumber, String company, String type, String brand, String model, String status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.company = company;
        this.type = type;
        this.brand = brand;
        this.model = model;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.overallDocumentStatus = "NO_DOCUMENTS";
    }

    public VehicleResponse(Long id, String vehicleNumber, String company, String type, String brand, String model,
                           String status, Long driverId, String driverName, String driverPhone,
                           String driverLicenseNumber, int documentCount, int maintenanceCount,
                           String overallDocumentStatus, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, vehicleNumber, company, type, brand, model, status, createdAt, updatedAt);
        this.driverId = driverId;
        this.driverName = driverName;
        this.driverPhone = driverPhone;
        this.driverLicenseNumber = driverLicenseNumber;
        this.documentCount = documentCount;
        this.maintenanceCount = maintenanceCount;
        this.overallDocumentStatus = overallDocumentStatus;
    }

    public static VehicleResponse fromEntity(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        String overallDocStatus = "NO_DOCUMENTS";
        int docCount = 0;
        int maintCount = 0;

        if (vehicle.getDocuments() != null && !vehicle.getDocuments().isEmpty()) {
            docCount = vehicle.getDocuments().size();
            boolean hasExpired = false;
            boolean hasExpiringSoon = false;
            for (VehicleDocument d : vehicle.getDocuments()) {
                String s = d.getExpiryStatus();
                if ("EXPIRED".equalsIgnoreCase(s)) {
                    hasExpired = true;
                } else if ("EXPIRING_SOON".equalsIgnoreCase(s)) {
                    hasExpiringSoon = true;
                }
            }
            if (hasExpired) {
                overallDocStatus = "EXPIRED";
            } else if (hasExpiringSoon) {
                overallDocStatus = "EXPIRING_SOON";
            } else {
                overallDocStatus = "VALID";
            }
        }

        if (vehicle.getMaintenanceRecords() != null) {
            maintCount = vehicle.getMaintenanceRecords().size();
        }

        Long driverId = null;
        String driverName = null;
        String driverPhone = null;
        String driverLicense = null;

        if (vehicle.getDriver() != null) {
            driverId = vehicle.getDriver().getId();
            driverName = vehicle.getDriver().getName();
            driverPhone = vehicle.getDriver().getPhone();
            driverLicense = vehicle.getDriver().getLicenseNumber();
        }

        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getCompany(),
                vehicle.getType(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getStatus(),
                driverId,
                driverName,
                driverPhone,
                driverLicense,
                docCount,
                maintCount,
                overallDocStatus,
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public String getDriverLicenseNumber() {
        return driverLicenseNumber;
    }

    public void setDriverLicenseNumber(String driverLicenseNumber) {
        this.driverLicenseNumber = driverLicenseNumber;
    }

    public int getDocumentCount() {
        return documentCount;
    }

    public void setDocumentCount(int documentCount) {
        this.documentCount = documentCount;
    }

    public int getMaintenanceCount() {
        return maintenanceCount;
    }

    public void setMaintenanceCount(int maintenanceCount) {
        this.maintenanceCount = maintenanceCount;
    }

    public String getOverallDocumentStatus() {
        return overallDocumentStatus;
    }

    public void setOverallDocumentStatus(String overallDocumentStatus) {
        this.overallDocumentStatus = overallDocumentStatus;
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
