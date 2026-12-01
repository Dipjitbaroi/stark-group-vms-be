package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.MaintenanceRecord;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.dto.MaintenanceRecordRequest;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.dto.MaintenanceSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.exception.MaintenanceRecordNotFoundException;
import com.starkgroup.vms.exception.VehicleNotFoundException;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.MaintenanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceRecordRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceServiceImpl(MaintenanceRecordRepository maintenanceRepository,
                                  VehicleRepository vehicleRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public MaintenanceRecordResponse createRecord(Long vehicleId, MaintenanceRecordRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId));

        MaintenanceRecord record = new MaintenanceRecord(
                vehicle,
                request.getServiceDate(),
                request.getMaintenanceType(),
                request.getCost(),
                request.getWorkshopVendor(),
                request.getNotes(),
                request.getStatus()
        );

        // If maintenance is ongoing or in progress, update vehicle status to Maintenance
        if ("IN_PROGRESS".equalsIgnoreCase(request.getStatus()) || "SCHEDULED".equalsIgnoreCase(request.getStatus())) {
            vehicle.setStatus("Maintenance");
            vehicleRepository.save(vehicle);
        }

        MaintenanceRecord saved = maintenanceRepository.save(record);
        return MaintenanceRecordResponse.fromEntity(saved);
    }

    @Override
    public MaintenanceRecordResponse updateRecord(Long id, MaintenanceRecordRequest request) {
        MaintenanceRecord existing = maintenanceRepository.findById(id)
                .orElseThrow(() -> new MaintenanceRecordNotFoundException("Maintenance record not found with ID: " + id));

        existing.setServiceDate(request.getServiceDate());
        existing.setMaintenanceType(request.getMaintenanceType());
        existing.setCost(request.getCost());
        existing.setWorkshopVendor(request.getWorkshopVendor());
        existing.setNotes(request.getNotes());
        existing.setStatus(request.getStatus());

        MaintenanceRecord saved = maintenanceRepository.save(existing);
        return MaintenanceRecordResponse.fromEntity(saved);
    }

    @Override
    public void deleteRecord(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new MaintenanceRecordNotFoundException("Maintenance record not found with ID: " + id);
        }
        maintenanceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRecordResponse getRecordById(Long id) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new MaintenanceRecordNotFoundException("Maintenance record not found with ID: " + id));
        return MaintenanceRecordResponse.fromEntity(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponse> getRecordsByVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId);
        }
        return maintenanceRepository.findByVehicleIdOrderByServiceDateDesc(vehicleId).stream()
                .map(MaintenanceRecordResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponse> getAllRecords(String search, String status) {
        Specification<MaintenanceRecord> spec = buildSpecification(search, status);
        return maintenanceRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "serviceDate")).stream()
                .map(MaintenanceRecordResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MaintenanceRecordResponse> getRecordsPaginated(String search, String status, Pageable pageable) {
        Specification<MaintenanceRecord> spec = buildSpecification(search, status);
        Page<MaintenanceRecord> page = maintenanceRepository.findAll(spec, pageable);
        return PageResponse.fromPage(page.map(MaintenanceRecordResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceSummaryResponse getMaintenanceSummary() {
        long total = maintenanceRepository.count();
        long completed = maintenanceRepository.countByStatusIgnoreCase("COMPLETED");
        long inProgress = maintenanceRepository.countByStatusIgnoreCase("IN_PROGRESS");
        long scheduled = maintenanceRepository.countByStatusIgnoreCase("SCHEDULED");
        BigDecimal totalCost = maintenanceRepository.sumTotalCost();
        return new MaintenanceSummaryResponse(
                total,
                completed,
                inProgress,
                scheduled,
                totalCost != null ? totalCost : BigDecimal.ZERO
        );
    }

    private Specification<MaintenanceRecord> buildSpecification(String search, String status) {
        Specification<MaintenanceRecord> spec = (root, query, cb) -> cb.conjunction();

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("All")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("maintenanceType")), pattern),
                    cb.like(cb.lower(root.get("workshopVendor")), pattern),
                    cb.like(cb.lower(root.get("vehicle").get("vehicleNumber")), pattern)
            ));
        }

        return spec;
    }
}
