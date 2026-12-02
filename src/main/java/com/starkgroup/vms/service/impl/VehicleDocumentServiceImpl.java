package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.dto.DocumentSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.exception.DocumentNotFoundException;
import com.starkgroup.vms.exception.InvalidDocumentException;
import com.starkgroup.vms.exception.VehicleNotFoundException;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.CloudinaryService;
import com.starkgroup.vms.service.VehicleDocumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class VehicleDocumentServiceImpl implements VehicleDocumentService {

    private static final Logger log = LoggerFactory.getLogger(VehicleDocumentServiceImpl.class);
    private static final Set<String> EXPIRY_REQUIRED_TYPES = Set.of(
            "TAX_TOKEN",
            "INSURANCE",
            "FITNESS_CERTIFICATE"
    );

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

        validateExpiryDateRequirement(request.getDocumentType(), request.getExpiryDate());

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
            fileUrl = "";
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

        String effectiveType = (request.getDocumentType() != null && !request.getDocumentType().isBlank())
                ? request.getDocumentType()
                : doc.getDocumentType();
        validateExpiryDateRequirement(effectiveType, request.getExpiryDate());

        if (file != null && !file.isEmpty()) {
            try {
                cloudinaryService.deleteFileIfOwned(doc.getPublicId(), doc.getFileUrl());
                Map<String, String> uploadResult = cloudinaryService.uploadFile(file, "vms/documents/" + vehicle.getVehicleNumber());
                doc.setFileUrl(uploadResult.get("url"));
                doc.setPublicId(uploadResult.get("publicId"));
            } catch (IOException e) {
                log.error("Failed to re-upload document to Cloudinary", e);
                throw new RuntimeException("Failed to update document file: " + e.getMessage());
            }
        } else if (request.getFileUrl() != null) {
            String trimmedUrl = request.getFileUrl().trim();
            if (trimmedUrl.isEmpty()) {
                cloudinaryService.deleteFileIfOwned(doc.getPublicId(), doc.getFileUrl());
                doc.setFileUrl("");
                doc.setPublicId(null);
            } else {
                if (!trimmedUrl.equals(doc.getFileUrl())) {
                    cloudinaryService.deleteFileIfOwned(doc.getPublicId(), doc.getFileUrl());
                    doc.setPublicId(request.getPublicId());
                } else if (request.getPublicId() != null) {
                    doc.setPublicId(request.getPublicId());
                }
                doc.setFileUrl(trimmedUrl);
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
    public PageResponse<VehicleDocumentResponse> getDocumentsPaginated(
            String search, String documentType, String expiryStatus, Long vehicleId, Pageable pageable) {
        Specification<VehicleDocument> spec = buildSpecification(search, documentType, expiryStatus, vehicleId);
        Page<VehicleDocument> page = documentRepository.findAll(spec, pageable);
        return PageResponse.fromPage(page.map(VehicleDocumentResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentSummaryResponse getDocumentSummary() {
        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        long total = documentRepository.count();
        long expired = documentRepository.countExpiredNonRegistrationDocuments(today);
        long expiringSoon = documentRepository.countExpiringSoonNonRegistrationDocuments(today, in30Days);
        long valid = documentRepository.countValidNonRegistrationDocuments(in30Days);
        long permanent = documentRepository.countPermanentDocuments();
        return new DocumentSummaryResponse(total, expired, expiringSoon, valid, permanent);
    }

    private Specification<VehicleDocument> buildSpecification(
            String search, String documentType, String expiryStatus, Long vehicleId) {
        Specification<VehicleDocument> spec = (root, query, cb) -> cb.conjunction();

        if (vehicleId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("vehicle").get("id"), vehicleId));
        }

        if (documentType != null && !documentType.isBlank() && !documentType.equalsIgnoreCase("ALL")) {
            String normalizedType = documentType.trim().toUpperCase();
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.upper(root.get("documentType")), normalizedType));
        }

        if (expiryStatus != null && !expiryStatus.isBlank() && !expiryStatus.equalsIgnoreCase("ALL")) {
            String normalizedStatus = expiryStatus.trim().toUpperCase();
            LocalDate today = LocalDate.now();
            LocalDate in30Days = today.plusDays(30);

            switch (normalizedStatus) {
                case "PERMANENT" -> spec = spec.and((root, query, cb) -> cb.or(
                        cb.equal(cb.upper(root.get("documentType")), "REGISTRATION"),
                        cb.isNull(root.get("expiryDate"))
                ));
                case "EXPIRED" -> spec = spec.and((root, query, cb) -> cb.and(
                        cb.notEqual(cb.upper(root.get("documentType")), "REGISTRATION"),
                        cb.isNotNull(root.get("expiryDate")),
                        cb.lessThan(root.get("expiryDate"), today)
                ));
                case "EXPIRING_SOON" -> spec = spec.and((root, query, cb) -> cb.and(
                        cb.notEqual(cb.upper(root.get("documentType")), "REGISTRATION"),
                        cb.isNotNull(root.get("expiryDate")),
                        cb.greaterThanOrEqualTo(root.get("expiryDate"), today),
                        cb.lessThanOrEqualTo(root.get("expiryDate"), in30Days)
                ));
                case "VALID" -> spec = spec.and((root, query, cb) -> cb.and(
                        cb.notEqual(cb.upper(root.get("documentType")), "REGISTRATION"),
                        cb.isNotNull(root.get("expiryDate")),
                        cb.greaterThan(root.get("expiryDate"), in30Days)
                ));
                default -> {
                }
            }
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.join("vehicle", jakarta.persistence.criteria.JoinType.LEFT).get("vehicleNumber")), pattern),
                    cb.like(cb.lower(cb.coalesce(root.get("documentNumber"), "")), pattern),
                    cb.like(cb.lower(cb.coalesce(root.get("documentType"), "")), pattern),
                    cb.like(cb.lower(cb.coalesce(root.get("notes"), "")), pattern)
            ));
        }

        return spec;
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

        cloudinaryService.deleteFileIfOwned(doc.getPublicId(), doc.getFileUrl());

        documentRepository.delete(doc);
    }

    @Override
    public VehicleDocumentResponse removeDocumentFile(Long vehicleId, Long docId) {
        VehicleDocument doc = documentRepository.findById(docId)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + docId));

        if (!doc.getVehicle().getId().equals(vehicleId)) {
            throw new DocumentNotFoundException("Document " + docId + " does not belong to vehicle " + vehicleId);
        }

        cloudinaryService.deleteFileIfOwned(doc.getPublicId(), doc.getFileUrl());
        doc.setFileUrl("");
        doc.setPublicId(null);

        VehicleDocument saved = documentRepository.save(doc);
        return VehicleDocumentResponse.fromEntity(saved);
    }

    private void validateExpiryDateRequirement(String documentType, LocalDate expiryDate) {
        if (documentType == null) {
            return;
        }
        String normalized = documentType.trim().toUpperCase(Locale.ENGLISH);
        if (EXPIRY_REQUIRED_TYPES.contains(normalized) && expiryDate == null) {
            throw new InvalidDocumentException("Expiry date is required for " + normalized + " documents.");
        }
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
