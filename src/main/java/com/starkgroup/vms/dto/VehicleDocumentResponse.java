package com.starkgroup.vms.dto;

import com.starkgroup.vms.domain.VehicleDocument;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class VehicleDocumentResponse {

    private Long id;
    private Long vehicleId;
    private String vehicleNumber;
    private String documentType;
    private String documentNumber;
    private String fileUrl;
    private String publicId;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private LocalDate renewDate;
    private String notes;
    private String expiryStatus; // VALID, EXPIRING_SOON, EXPIRED
    private Long daysUntilExpiry;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VehicleDocumentResponse() {
    }

    public VehicleDocumentResponse(Long id, Long vehicleId, String vehicleNumber, String documentType,
                                   String documentNumber, String fileUrl, String publicId,
                                   LocalDate issueDate, LocalDate expiryDate, String notes,
                                   String expiryStatus, Long daysUntilExpiry,
                                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, vehicleId, vehicleNumber, documentType, documentNumber, fileUrl, publicId,
                issueDate, expiryDate, null, notes, expiryStatus, daysUntilExpiry, createdAt, updatedAt);
    }

    public VehicleDocumentResponse(Long id, Long vehicleId, String vehicleNumber, String documentType,
                                   String documentNumber, String fileUrl, String publicId,
                                   LocalDate issueDate, LocalDate expiryDate, LocalDate renewDate, String notes,
                                   String expiryStatus, Long daysUntilExpiry,
                                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.vehicleNumber = vehicleNumber;
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.fileUrl = fileUrl;
        this.publicId = publicId;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.renewDate = renewDate;
        this.notes = notes;
        this.expiryStatus = expiryStatus;
        this.daysUntilExpiry = daysUntilExpiry;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static VehicleDocumentResponse fromEntity(VehicleDocument doc) {
        if (doc == null) return null;
        return new VehicleDocumentResponse(
                doc.getId(),
                doc.getVehicle() != null ? doc.getVehicle().getId() : null,
                doc.getVehicle() != null ? doc.getVehicle().getVehicleNumber() : null,
                doc.getDocumentType(),
                doc.getDocumentNumber(),
                doc.getFileUrl(),
                doc.getPublicId(),
                doc.getIssueDate(),
                doc.getExpiryDate(),
                doc.getRenewDate(),
                doc.getNotes(),
                doc.getExpiryStatus(),
                doc.getDaysUntilExpiry(),
                doc.getCreatedAt(),
                doc.getUpdatedAt()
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

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getPublicId() {
        return publicId;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDate getRenewDate() {
        return renewDate;
    }

    public void setRenewDate(LocalDate renewDate) {
        this.renewDate = renewDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getExpiryStatus() {
        return expiryStatus;
    }

    public void setExpiryStatus(String expiryStatus) {
        this.expiryStatus = expiryStatus;
    }

    public Long getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(Long daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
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
