package com.starkgroup.vms.dto;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.Vehicle;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DriverResponse {

    private Long id;
    private String name;
    private String licenseNumber;
    private LocalDate licenseRenewDate;
    private LocalDate licenseExpiryDate;
    private String documentUrl;
    private String publicId;
    private String phone;
    private String email;
    private String status;
    private Long assignedVehicleId;
    private String assignedVehicleNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DriverResponse() {
    }

    public DriverResponse(Long id, String name, String licenseNumber, LocalDate licenseExpiryDate,
                          String phone, String email, String status, Long assignedVehicleId,
                          String assignedVehicleNumber, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, name, licenseNumber, null, licenseExpiryDate, null, null, phone, email, status,
             assignedVehicleId, assignedVehicleNumber, createdAt, updatedAt);
    }

    public DriverResponse(Long id, String name, String licenseNumber, LocalDate licenseRenewDate, LocalDate licenseExpiryDate,
                          String documentUrl, String publicId, String phone, String email, String status, Long assignedVehicleId,
                          String assignedVehicleNumber, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.licenseRenewDate = licenseRenewDate;
        this.licenseExpiryDate = licenseExpiryDate;
        this.documentUrl = documentUrl;
        this.publicId = publicId;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.assignedVehicleId = assignedVehicleId;
        this.assignedVehicleNumber = assignedVehicleNumber;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static DriverResponse fromEntity(Driver driver) {
        return fromEntity(driver, null);
    }

    public static DriverResponse fromEntity(Driver driver, Vehicle assignedVehicle) {
        if (driver == null) return null;
        return new DriverResponse(
                driver.getId(),
                driver.getName(),
                driver.getLicenseNumber(),
                driver.getLicenseRenewDate(),
                driver.getLicenseExpiryDate(),
                driver.getDocumentUrl(),
                driver.getPublicId(),
                driver.getPhone(),
                driver.getEmail(),
                driver.getStatus(),
                assignedVehicle != null ? assignedVehicle.getId() : null,
                assignedVehicle != null ? assignedVehicle.getVehicleNumber() : null,
                driver.getCreatedAt(),
                driver.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public LocalDate getLicenseRenewDate() {
        return licenseRenewDate;
    }

    public void setLicenseRenewDate(LocalDate licenseRenewDate) {
        this.licenseRenewDate = licenseRenewDate;
    }

    public LocalDate getLicenseIssueDate() {
        return licenseRenewDate;
    }

    public void setLicenseIssueDate(LocalDate licenseIssueDate) {
        this.licenseRenewDate = licenseIssueDate;
    }

    public LocalDate getLicenseExpiryDate() {
        return licenseExpiryDate;
    }

    public void setLicenseExpiryDate(LocalDate licenseExpiryDate) {
        this.licenseExpiryDate = licenseExpiryDate;
    }

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }

    public String getPublicId() {
        return publicId;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getAssignedVehicleId() {
        return assignedVehicleId;
    }

    public void setAssignedVehicleId(Long assignedVehicleId) {
        this.assignedVehicleId = assignedVehicleId;
    }

    public String getAssignedVehicleNumber() {
        return assignedVehicleNumber;
    }

    public void setAssignedVehicleNumber(String assignedVehicleNumber) {
        this.assignedVehicleNumber = assignedVehicleNumber;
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
