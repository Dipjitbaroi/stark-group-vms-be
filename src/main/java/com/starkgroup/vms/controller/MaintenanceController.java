package com.starkgroup.vms.controller;

import com.starkgroup.vms.dto.MaintenanceRecordRequest;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.dto.MaintenanceSummaryResponse;
import com.starkgroup.vms.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/api/vehicles/{vehicleId}/maintenance")
    public ResponseEntity<List<MaintenanceRecordResponse>> getVehicleMaintenanceHistory(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(maintenanceService.getRecordsByVehicle(vehicleId));
    }

    @PostMapping("/api/vehicles/{vehicleId}/maintenance")
    public ResponseEntity<MaintenanceRecordResponse> createRecord(
            @PathVariable Long vehicleId,
            @Valid @RequestBody MaintenanceRecordRequest request) {
        MaintenanceRecordResponse created = maintenanceService.createRecord(vehicleId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/api/maintenance")
    public ResponseEntity<?> getAllRecords(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(defaultValue = "serviceDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        if (page != null) {
            int pageSize = (size != null && size > 0) ? size : 10;
            Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
            PageRequest pageable = PageRequest.of(page, pageSize, Sort.by(direction, sortBy));
            return ResponseEntity.ok(maintenanceService.getRecordsPaginated(search, status, pageable));
        }

        return ResponseEntity.ok(maintenanceService.getAllRecords(search, status));
    }

    @GetMapping("/api/maintenance/summary")
    public ResponseEntity<MaintenanceSummaryResponse> getMaintenanceSummary() {
        return ResponseEntity.ok(maintenanceService.getMaintenanceSummary());
    }

    @GetMapping("/api/maintenance/{id}")
    public ResponseEntity<MaintenanceRecordResponse> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.getRecordById(id));
    }

    @PutMapping("/api/maintenance/{id}")
    public ResponseEntity<MaintenanceRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRecordRequest request) {
        MaintenanceRecordResponse updated = maintenanceService.updateRecord(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/maintenance/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        maintenanceService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
