package com.starkgroup.vms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class DriverRequest {

    @NotBlank(message = "Driver name is required")
    @Size(max = 100, message = "Driver name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "License number is required")
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate licenseRenewDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate licenseExpiryDate;

    @NotBlank(message = "Phone number is required")
    @Size(max = 30, message = "Phone number must not exceed 30 characters")
    private String phone;

    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Status is required")
    @Size(max = 30, message = "Status must not exceed 30 characters")
    private String status; // ACTIVE, INACTIVE, ON_LEAVE

    private String documentUrl;
    private String publicId;
    private Long assignedVehicleId;

    public DriverRequest() {
    }

    public DriverRequest(String name, String licenseNumber, LocalDate licenseExpiryDate, String phone, String email, String status) {
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.licenseExpiryDate = licenseExpiryDate;
        this.phone = phone;
        this.email = email;
        this.status = status;
    }

    public DriverRequest(String name, String licenseNumber, LocalDate licenseRenewDate, LocalDate licenseExpiryDate, String phone, String email, String status) {
        this.name = name;
        this.licenseNumber = licenseNumber;
        this.licenseRenewDate = licenseRenewDate;
        this.licenseExpiryDate = licenseExpiryDate;
        this.phone = phone;
        this.email = email;
        this.status = status;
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

    public Long getAssignedVehicleId() {
        return assignedVehicleId;
    }

    public void setAssignedVehicleId(Long assignedVehicleId) {
        this.assignedVehicleId = assignedVehicleId;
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
}
