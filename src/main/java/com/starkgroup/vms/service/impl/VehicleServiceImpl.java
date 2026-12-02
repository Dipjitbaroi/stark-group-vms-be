package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.dto.VehicleRequest;
import com.starkgroup.vms.dto.VehicleResponse;
import com.starkgroup.vms.dto.VehicleSummaryResponse;
import com.starkgroup.vms.exception.DriverNotFoundException;
import com.starkgroup.vms.exception.DuplicateVehicleNumberException;
import com.starkgroup.vms.exception.ResourceConflictException;
import com.starkgroup.vms.exception.VehicleNotFoundException;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.VehicleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              DriverRepository driverRepository,
                              VehicleDocumentRepository documentRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
    }

    @Override
    public VehicleResponse createVehicle(VehicleRequest request) {
        String normalizedNumber = normalizeVehicleNumber(request.getVehicleNumber());

        if (vehicleRepository.existsByVehicleNumberIgnoreCase(normalizedNumber)) {
            throw new DuplicateVehicleNumberException("Vehicle with number '" + normalizedNumber + "' already exists.");
        }

        Vehicle vehicle = new Vehicle(
                normalizedNumber,
                request.getCompany(),
                request.getType(),
                request.getBrand(),
                request.getModel(),
                request.getStatus()
        );

        if (request.getDriverId() != null) {
            Driver driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + request.getDriverId()));
            ensureDriverAvailableForVehicle(driver, null);
            vehicle.setDriver(driver);
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        return getAllVehicles(null, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles(String search, String status, String company, String type) {
        Specification<Vehicle> spec = buildSpecification(search, status, company, type, null);
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        return vehicleRepository.findAll(spec, sort)
                .stream()
                .map(VehicleResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> getVehiclesPaginated(String search, String status, String company, String type, Long driverId, Pageable pageable) {
        Specification<Vehicle> spec = buildSpecification(search, status, company, type, driverId);
        Page<Vehicle> page = vehicleRepository.findAll(spec, pageable);
        return PageResponse.fromPage(page.map(VehicleResponse::fromEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleSummaryResponse getVehicleSummary() {
        long total = vehicleRepository.count();
        long active = vehicleRepository.countByStatusIgnoreCase("Active");
        long maintenance = vehicleRepository.countByStatusIgnoreCase("Maintenance")
                + vehicleRepository.countByStatusIgnoreCase("Under Maintenance");
        long inactive = vehicleRepository.countByStatusIgnoreCase("Inactive");
        return new VehicleSummaryResponse(total, active, maintenance, inactive);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));
        return VehicleResponse.fromEntity(vehicle);
    }

    @Override
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle existing = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));

        String normalizedNumber = normalizeVehicleNumber(request.getVehicleNumber());

        if (vehicleRepository.existsByVehicleNumberIgnoreCaseAndIdNot(normalizedNumber, id)) {
            throw new DuplicateVehicleNumberException("Vehicle with number '" + normalizedNumber + "' already exists.");
        }

        existing.setVehicleNumber(normalizedNumber);
        existing.setCompany(request.getCompany());
        existing.setType(request.getType());
        existing.setBrand(request.getBrand());
        existing.setModel(request.getModel());
        existing.setStatus(request.getStatus());

        if (request.getDriverId() != null) {
            Driver driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + request.getDriverId()));
            ensureDriverAvailableForVehicle(driver, id);
            existing.setDriver(driver);
        } else {
            existing.setDriver(null);
        }

        Vehicle updated = vehicleRepository.save(existing);
        return VehicleResponse.fromEntity(updated);
    }

    @Override
    public VehicleResponse assignDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + driverId));

        ensureDriverAvailableForVehicle(driver, vehicleId);

        vehicle.setDriver(driver);
        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    @Override
    public VehicleResponse unassignDriver(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + vehicleId));

        vehicle.setDriver(null);
        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    @Override
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found with ID: " + id));

        boolean hasDriver = vehicle.getDriver() != null;
        boolean hasDocuments = documentRepository.existsByVehicleId(id);

        if (hasDriver && hasDocuments) {
            throw new ResourceConflictException(
                    "Cannot delete vehicle '" + vehicle.getVehicleNumber()
                            + "' because it has an assigned driver and attached documents. Unassign the driver and remove documents first."
            );
        }
        if (hasDriver) {
            throw new ResourceConflictException(
                    "Cannot delete vehicle '" + vehicle.getVehicleNumber()
                            + "' because driver '" + vehicle.getDriver().getName()
                            + "' is assigned to it. Unassign the driver first."
            );
        }
        if (hasDocuments) {
            throw new ResourceConflictException(
                    "Cannot delete vehicle '" + vehicle.getVehicleNumber()
                            + "' because it still has attached documents. Delete its documents first."
            );
        }

        vehicleRepository.deleteById(id);
    }

    private void ensureDriverAvailableForVehicle(Driver driver, Long targetVehicleId) {
        List<Vehicle> currentlyAssigned = vehicleRepository.findByDriverId(driver.getId());
        for (Vehicle assigned : currentlyAssigned) {
            if (targetVehicleId == null || !assigned.getId().equals(targetVehicleId)) {
                throw new ResourceConflictException(
                        "Driver '" + driver.getName() + "' is already assigned to vehicle '" + assigned.getVehicleNumber() + "'."
                );
            }
        }
    }

    private Specification<Vehicle> buildSpecification(String search, String status, String company, String type, Long driverId) {
        Specification<Vehicle> spec = (root, query, cb) -> cb.conjunction();

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("All")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
        }

        if (company != null && !company.isBlank() && !company.equalsIgnoreCase("All")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("company"), company.trim()));
        }

        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("All")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("type"), type.trim()));
        }

        if (driverId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("driver").get("id"), driverId));
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("vehicleNumber")), pattern),
                    cb.like(cb.lower(root.get("brand")), pattern),
                    cb.like(cb.lower(root.get("model")), pattern),
                    cb.like(cb.lower(root.get("company")), pattern),
                    cb.like(cb.lower(root.get("type")), pattern),
                    cb.like(cb.lower(root.join("driver", jakarta.persistence.criteria.JoinType.LEFT).get("name")), pattern)
            ));
        }

        return spec;
    }

    private String normalizeVehicleNumber(String vehicleNumber) {
        return vehicleNumber != null ? vehicleNumber.trim() : "";
    }
}
