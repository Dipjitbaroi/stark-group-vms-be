package com.starkgroup.vms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(name = "license_renew_date")
    private LocalDate licenseRenewDate;

    @Column(name = "license_expiry_date")
    private LocalDate licenseExpiryDate;

    @Column(name = "document_url", length = 1000)
    private String documentUrl;

    @Column(name = "public_id", length = 255)
    private String publicId;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "status", nullable = false, length = 30)
    private String status; // ACTIVE, INACTIVE, ON_LEAVE

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Driver() {
    }

    public Driver(String name, String licenseNumber, LocalDate licenseExpiryDate, String phone, String email, String status) {
        this.name = name != null ? name.trim() : null;
        this.licenseNumber = licenseNumber != null ? licenseNumber.trim() : null;
        this.licenseExpiryDate = licenseExpiryDate;
        this.phone = phone != null ? phone.trim() : null;
        this.email = email != null ? email.trim() : null;
        this.status = status != null ? status.trim() : "ACTIVE";
    }

    public Driver(Long id, String name, String licenseNumber, LocalDate licenseExpiryDate, String phone, String email, String status) {
        this(name, licenseNumber, licenseExpiryDate, phone, email, status);
        this.id = id;
    }

    @PrePersist
    public void prePersist() {
        if (this.name != null) this.name = this.name.trim();
        if (this.licenseNumber != null) this.licenseNumber = this.licenseNumber.trim();
        if (this.phone != null) this.phone = this.phone.trim();
        if (this.email != null) this.email = this.email.trim();
        if (this.status == null || this.status.isBlank()) this.status = "ACTIVE";
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        if (this.name != null) this.name = this.name.trim();
        if (this.licenseNumber != null) this.licenseNumber = this.licenseNumber.trim();
        if (this.phone != null) this.phone = this.phone.trim();
        if (this.email != null) this.email = this.email.trim();
        this.updatedAt = LocalDateTime.now();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Driver driver)) return false;
        return Objects.equals(id, driver.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
