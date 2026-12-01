package com.starkgroup.vms.service;

import com.starkgroup.vms.dto.MaintenanceRecordRequest;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.dto.MaintenanceSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MaintenanceService {

    MaintenanceRecordResponse createRecord(Long vehicleId, MaintenanceRecordRequest request);

    MaintenanceRecordResponse updateRecord(Long id, MaintenanceRecordRequest request);

    void deleteRecord(Long id);

    MaintenanceRecordResponse getRecordById(Long id);

    List<MaintenanceRecordResponse> getRecordsByVehicle(Long vehicleId);

    List<MaintenanceRecordResponse> getAllRecords(String search, String status);

    PageResponse<MaintenanceRecordResponse> getRecordsPaginated(String search, String status, Pageable pageable);

    MaintenanceSummaryResponse getMaintenanceSummary();
}
