package com.starkgroup.vms.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class VehicleDocumentRequest {

    @NotBlank(message = "Document type is required")
    private String documentType; // REGISTRATION, TAX_TOKEN, INSURANCE, FITNESS_CERTIFICATE, OTHER

    private String documentNumber;

    private String fileUrl;

    private String publicId;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private LocalDate renewDate;

    private String notes;

    public VehicleDocumentRequest() {
    }

    public VehicleDocumentRequest(String documentType, String documentNumber, String fileUrl,
                                  String publicId, LocalDate issueDate, LocalDate expiryDate, String notes) {
        this(documentType, documentNumber, fileUrl, publicId, issueDate, expiryDate, null, notes);
    }

    public VehicleDocumentRequest(String documentType, String documentNumber, String fileUrl,
                                  String publicId, LocalDate issueDate, LocalDate expiryDate, LocalDate renewDate, String notes) {
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.fileUrl = fileUrl;
        this.publicId = publicId;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.renewDate = renewDate;
        this.notes = notes;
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
}
