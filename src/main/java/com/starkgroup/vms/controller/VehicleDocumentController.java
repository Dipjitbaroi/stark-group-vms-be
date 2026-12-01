package com.starkgroup.vms.controller;

import com.starkgroup.vms.dto.DocumentSummaryResponse;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.service.VehicleDocumentService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
public class VehicleDocumentController {

    private final VehicleDocumentService documentService;

    public VehicleDocumentController(VehicleDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/api/vehicles/{vehicleId}/documents")
    public ResponseEntity<List<VehicleDocumentResponse>> getDocumentsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(documentService.getDocumentsByVehicle(vehicleId));
    }

    @GetMapping("/api/documents")
    public ResponseEntity<?> getAllDocuments(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) String expiryStatus,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        if (page != null) {
            int pageSize = (size != null && size > 0) ? size : 10;
            Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
            PageRequest pageable = PageRequest.of(page, pageSize, Sort.by(direction, sortBy));
            return ResponseEntity.ok(documentService.getDocumentsPaginated(
                    search, documentType, expiryStatus, vehicleId, pageable));
        }

        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/api/documents/summary")
    public ResponseEntity<DocumentSummaryResponse> getDocumentSummary() {
        return ResponseEntity.ok(documentService.getDocumentSummary());
    }

    @GetMapping("/api/documents/{docId}")
    public ResponseEntity<VehicleDocumentResponse> getDocumentById(@PathVariable Long docId) {
        return ResponseEntity.ok(documentService.getDocumentById(docId));
    }

    @GetMapping("/api/documents/expiring")
    public ResponseEntity<List<VehicleDocumentResponse>> getExpiringDocuments(
            @RequestParam(defaultValue = "30") int withinDays) {
        return ResponseEntity.ok(documentService.getExpiringDocuments(withinDays));
    }

    @PostMapping(value = "/api/vehicles/{vehicleId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VehicleDocumentResponse> uploadDocument(
            @PathVariable Long vehicleId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "documentNumber", required = false) String documentNumber,
            @RequestParam(value = "issueDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issueDate,
            @RequestParam(value = "expiryDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam(value = "renewDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate renewDate,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam(value = "fileUrl", required = false) String fileUrl) {

        VehicleDocumentRequest request = new VehicleDocumentRequest(
                documentType, documentNumber, fileUrl, null, issueDate, expiryDate, renewDate, notes
        );

        VehicleDocumentResponse created = documentService.uploadAndCreateDocument(vehicleId, file, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping(value = "/api/vehicles/{vehicleId}/documents", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VehicleDocumentResponse> createDocumentJson(
            @PathVariable Long vehicleId,
            @RequestBody VehicleDocumentRequest request) {
        VehicleDocumentResponse created = documentService.createDocument(vehicleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping(value = "/api/vehicles/{vehicleId}/documents/{docId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VehicleDocumentResponse> updateDocumentMultipart(
            @PathVariable Long vehicleId,
            @PathVariable Long docId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "documentType", required = false) String documentType,
            @RequestParam(value = "documentNumber", required = false) String documentNumber,
            @RequestParam(value = "issueDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issueDate,
            @RequestParam(value = "expiryDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDate,
            @RequestParam(value = "renewDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate renewDate,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam(value = "fileUrl", required = false) String fileUrl) {

        VehicleDocumentRequest request = new VehicleDocumentRequest(
                documentType, documentNumber, fileUrl, null, issueDate, expiryDate, renewDate, notes
        );

        VehicleDocumentResponse updated = documentService.updateDocument(vehicleId, docId, file, request);
        return ResponseEntity.ok(updated);
    }

    @PutMapping(value = "/api/vehicles/{vehicleId}/documents/{docId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VehicleDocumentResponse> updateDocumentJson(
            @PathVariable Long vehicleId,
            @PathVariable Long docId,
            @RequestBody VehicleDocumentRequest request) {
        VehicleDocumentResponse updated = documentService.updateDocument(vehicleId, docId, null, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/vehicles/{vehicleId}/documents/{docId}/file")
    public ResponseEntity<VehicleDocumentResponse> removeDocumentFile(
            @PathVariable Long vehicleId,
            @PathVariable Long docId) {
        return ResponseEntity.ok(documentService.removeDocumentFile(vehicleId, docId));
    }

    @DeleteMapping("/api/vehicles/{vehicleId}/documents/{docId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long vehicleId,
            @PathVariable Long docId) {
        documentService.deleteDocument(vehicleId, docId);
        return ResponseEntity.noContent().build();
    }
}
