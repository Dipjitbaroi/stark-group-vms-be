package com.starkgroup.vms.service;

import com.starkgroup.vms.dto.DocumentSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface VehicleDocumentService {

    VehicleDocumentResponse uploadAndCreateDocument(Long vehicleId, MultipartFile file, VehicleDocumentRequest request);

    VehicleDocumentResponse createDocument(Long vehicleId, VehicleDocumentRequest request);

    VehicleDocumentResponse updateDocument(Long vehicleId, Long docId, MultipartFile file, VehicleDocumentRequest request);

    List<VehicleDocumentResponse> getDocumentsByVehicle(Long vehicleId);

    List<VehicleDocumentResponse> getAllDocuments();

    PageResponse<VehicleDocumentResponse> getDocumentsPaginated(
            String search, String documentType, String expiryStatus, Long vehicleId, Pageable pageable);

    DocumentSummaryResponse getDocumentSummary();

    VehicleDocumentResponse getDocumentById(Long docId);

    void deleteDocument(Long vehicleId, Long docId);

    VehicleDocumentResponse removeDocumentFile(Long vehicleId, Long docId);

    List<VehicleDocumentResponse> getExpiringDocuments(int withinDays);
}
