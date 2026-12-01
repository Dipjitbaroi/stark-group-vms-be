package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.exception.DocumentNotFoundException;
import com.starkgroup.vms.exception.VehicleNotFoundException;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.CloudinaryService;
import com.starkgroup.vms.service.VehicleDocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class VehicleDocumentServiceImpl implements VehicleDocumentService {

    private static final Logger log = LoggerFactory.getLogger(VehicleDocumentServiceImpl.class);

    private final VehicleDocumentRepository documentRepository;
    private final VehicleRepository vehicleRepository;
    private final CloudinaryService cloudinaryService;

    public VehicleDocumentServiceImpl(VehicleDocumentRepository documentRepository,
                                      VehicleRepository vehicleRepository,
                                      CloudinaryService cloudinaryService) {
        this.documentRepository = documentRepository;
        this.vehicleRepository = vehicleRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Override
    public VehicleDocumentResponse uploadAndCreateDocument(Long vehicleId, MultipartFile file, VehicleDocumentRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId));

        String fileUrl = request.getFileUrl();
        String publicId = request.getPublicId();

        if (file != null && !file.isEmpty()) {
            try {
                Map<String, String> uploadResult = cloudinaryService.uploadFile(file, "vms/documents/" + vehicle.getVehicleNumber());
                fileUrl = uploadResult.get("url");
                publicId = uploadResult.get("publicId");
            } catch (IOException e) {
                log.error("Failed to upload document to Cloudinary", e);
                throw new RuntimeException("Failed to upload document file: " + e.getMessage());
            }
        }

        if (fileUrl == null || fileUrl.isBlank()) {
            fileUrl = "https://res.cloudinary.com/stark-vms/image/upload/v1700000000/placeholder-document.pdf";
        }

        VehicleDocument doc = new VehicleDocument(
                vehicle,
                request.getDocumentType(),
                request.getDocumentNumber(),
                fileUrl,
                publicId,
                request.getIssueDate(),
                request.getExpiryDate(),
                request.getRenewDate(),
                request.getNotes()
        );

        VehicleDocument saved = documentRepository.save(doc);
        return VehicleDocumentResponse.fromEntity(saved);
    }

    @Override
    public VehicleDocumentResponse createDocument(Long vehicleId, VehicleDocumentRequest request) {
        return uploadAndCreateDocument(vehicleId, null, request);
    }

    @Override
    public VehicleDocumentResponse updateDocument(Long vehicleId, Long docId, MultipartFile file, VehicleDocumentRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId));

        VehicleDocument doc = documentRepository.findById(docId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + docId));

        if (!doc.getVehicle().getId().equals(vehicleId)) {
            throw new DocumentNotFoundException("Document " + docId + " does not belong to vehicle " + vehicleId);
        }

        if (file != null && !file.isEmpty()) {
            try {
                // If old publicId exists, clean up from Cloudinary
                if (doc.getPublicId() != null) {
                    cloudinaryService.deleteFile(doc.getPublicId());
                }
                Map<String, String> uploadResult = cloudinaryService.uploadFile(file, "vms/documents/" + vehicle.getVehicleNumber());
                doc.setFileUrl(uploadResult.get("url"));
                doc.setPublicId(uploadResult.get("publicId"));
            } catch (IOException e) {
                log.error("Failed to re-upload document to Cloudinary", e);
                throw new RuntimeException("Failed to update document file: " + e.getMessage());
            }
        } else if (request.getFileUrl() != null && !request.getFileUrl().isBlank()) {
            doc.setFileUrl(request.getFileUrl());
            if (request.getPublicId() != null) {
                doc.setPublicId(request.getPublicId());
            }
        }

        if (request.getDocumentType() != null && !request.getDocumentType().isBlank()) {
            doc.setDocumentType(request.getDocumentType());
        }
        doc.setDocumentNumber(request.getDocumentNumber());
        doc.setIssueDate(request.getIssueDate());
        doc.setExpiryDate(request.getExpiryDate());
        doc.setRenewDate(request.getRenewDate());
        doc.setNotes(request.getNotes());

        VehicleDocument saved = documentRepository.save(doc);
        return VehicleDocumentResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getDocumentsByVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId);
        }
        return documentRepository.findByVehicleIdOrderByCreatedAtDesc(vehicleId).stream()
                .map(VehicleDocumentResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getAllDocuments() {
        return documentRepository.findAllWithVehicle().stream()
                .map(VehicleDocumentResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleDocumentResponse getDocumentById(Long docId) {
        VehicleDocument doc = documentRepository.findById(docId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + docId));
        return VehicleDocumentResponse.fromEntity(doc);
    }

    @Override
    public void deleteDocument(Long vehicleId, Long docId) {
        VehicleDocument doc = documentRepository.findById(docId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + docId));

        if (!doc.getVehicle().getId().equals(vehicleId)) {
            throw new DocumentNotFoundException("Document " + docId + " does not belong to vehicle " + vehicleId);
        }

        if (doc.getPublicId() != null) {
            cloudinaryService.deleteFile(doc.getPublicId());
        }

        documentRepository.delete(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getExpiringDocuments(int withinDays) {
        LocalDate threshold = LocalDate.now().plusDays(withinDays);
        return documentRepository.findUrgentExpiringDocuments(threshold).stream()
                .map(VehicleDocumentResponse::fromEntity)
                .toList();
    }
}
