package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.dto.DriverRequest;
import com.starkgroup.vms.dto.DriverResponse;
import com.starkgroup.vms.dto.DriverSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.exception.DriverNotFoundException;
import com.starkgroup.vms.exception.DuplicateLicenseNumberException;
import com.starkgroup.vms.exception.ResourceConflictException;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.CloudinaryService;
import com.starkgroup.vms.service.DriverService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class DriverServiceImpl implements DriverService {

    private static final Logger log = LoggerFactory.getLogger(DriverServiceImpl.class);

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final CloudinaryService cloudinaryService;

    public DriverServiceImpl(DriverRepository driverRepository,
                             VehicleRepository vehicleRepository,
                             CloudinaryService cloudinaryService) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Override
    public DriverResponse createDriver(DriverRequest request) {
        return createDriver(request, null);
    }

    @Override
    public DriverResponse createDriver(DriverRequest request, MultipartFile file) {
        String licenseNumber = request.getLicenseNumber() != null ? request.getLicenseNumber().trim() : "";
        if (driverRepository.existsByLicenseNumberIgnoreCase(licenseNumber)) {
            throw new DuplicateLicenseNumberException("Driver with license number '" + licenseNumber + "' already exists.");
        }

        String documentUrl = request.getDocumentUrl();
        String publicId = request.getPublicId();

        if (file != null && !file.isEmpty()) {
            try {
                String folder = "vms/drivers/" + licenseNumber.replaceAll("[^a-zA-Z0-9.-]", "_");
                Map<String, String> uploadResult = cloudinaryService.uploadFile(file, folder);
                documentUrl = uploadResult.get("url");
                publicId = uploadResult.get("publicId");
            } catch (IOException e) {
                log.error("Failed to upload driver license document", e);
                throw new RuntimeException("Failed to upload driver license document: " + e.getMessage());
            }
        }

        Driver driver = new Driver(
                request.getName(),
                licenseNumber,
                request.getLicenseExpiryDate(),
                request.getPhone(),
                request.getEmail(),
                request.getStatus()
        );
        driver.setLicenseRenewDate(request.getLicenseRenewDate());
        driver.setDocumentUrl(documentUrl);
        driver.setPublicId(publicId);

        Driver saved = driverRepository.save(driver);

        Vehicle assignedVehicle = null;
        if (request.getAssignedVehicleId() != null) {
            assignedVehicle = vehicleRepository.findById(request.getAssignedVehicleId()).orElse(null);
            if (assignedVehicle != null) {
                assignedVehicle.setDriver(saved);
                vehicleRepository.save(assignedVehicle);
            }
        }

        return DriverResponse.fromEntity(saved, assignedVehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + id));

        List<Vehicle> assignedVehicles = vehicleRepository.findByDriverId(id);
        Vehicle assigned = assignedVehicles.isEmpty() ? null : assignedVehicles.get(0);

        return DriverResponse.fromEntity(driver, assigned);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> getAllDrivers(String search, String status) {
        Specification<Driver> spec = buildSpecification(search, status);
        List<Driver> drivers = driverRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "id"));

        Map<Long, Vehicle> driverVehicleMap = getAssignedVehicleMap();

        return drivers.stream()
                .map(d -> DriverResponse.fromEntity(d, driverVehicleMap.get(d.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DriverResponse> getDriversPaginated(String search, String status, Pageable pageable) {
        Specification<Driver> spec = buildSpecification(search, status);
        Page<Driver> page = driverRepository.findAll(spec, pageable);

        Map<Long, Vehicle> driverVehicleMap = getAssignedVehicleMap();

        Page<DriverResponse> responsePage = page.map(d -> DriverResponse.fromEntity(d, driverVehicleMap.get(d.getId())));
        return PageResponse.fromPage(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> getAvailableDrivers() {
        return getAvailableDrivers(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> getAvailableDrivers(String search) {
        List<Driver> drivers = (search == null || search.isBlank())
                ? driverRepository.findAvailableDrivers()
                : driverRepository.searchAvailableDrivers(search.trim());
        return drivers.stream()
                .map(DriverResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverSummaryResponse getDriverSummary() {
        long total = driverRepository.count();
        long active = driverRepository.countByStatusIgnoreCase("ACTIVE");
        long assigned = vehicleRepository.countVehiclesWithDriver();
        long unassigned = Math.max(0, total - assigned);
        LocalDate today = LocalDate.now();
        long expired = driverRepository.countExpiredLicenses(today);
        long expiringSoon = driverRepository.countExpiringSoonLicenses(today, today.plusDays(30));
        return new DriverSummaryResponse(total, active, assigned, unassigned, expired, expiringSoon);
    }

    @Override
    public DriverResponse updateDriver(Long id, DriverRequest request) {
        return updateDriver(id, request, null);
    }

    @Override
    public DriverResponse updateDriver(Long id, DriverRequest request, MultipartFile file) {
        Driver existing = driverRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + id));

        String licenseNumber = request.getLicenseNumber() != null ? request.getLicenseNumber().trim() : "";
        if (driverRepository.existsByLicenseNumberIgnoreCaseAndIdNot(licenseNumber, id)) {
            throw new DuplicateLicenseNumberException("Driver with license number '" + licenseNumber + "' already exists.");
        }

        if (file != null && !file.isEmpty()) {
            try {
                cloudinaryService.deleteFileIfOwned(existing.getPublicId(), existing.getDocumentUrl());
                String folder = "vms/drivers/" + licenseNumber.replaceAll("[^a-zA-Z0-9.-]", "_");
                Map<String, String> uploadResult = cloudinaryService.uploadFile(file, folder);
                existing.setDocumentUrl(uploadResult.get("url"));
                existing.setPublicId(uploadResult.get("publicId"));
            } catch (IOException e) {
                log.error("Failed to upload driver license document on update", e);
                throw new RuntimeException("Failed to upload driver license document: " + e.getMessage());
            }
        } else if (request.getDocumentUrl() != null) {
            String trimmedUrl = request.getDocumentUrl().trim();
            if (trimmedUrl.isEmpty()) {
                cloudinaryService.deleteFileIfOwned(existing.getPublicId(), existing.getDocumentUrl());
                existing.setDocumentUrl(null);
                existing.setPublicId(null);
            } else {
                if (!trimmedUrl.equals(existing.getDocumentUrl())) {
                    cloudinaryService.deleteFileIfOwned(existing.getPublicId(), existing.getDocumentUrl());
                    existing.setPublicId(request.getPublicId());
                } else if (request.getPublicId() != null) {
                    existing.setPublicId(request.getPublicId());
                }
                existing.setDocumentUrl(trimmedUrl);
            }
        }

        existing.setName(request.getName());
        existing.setLicenseNumber(licenseNumber);
        existing.setLicenseRenewDate(request.getLicenseRenewDate());
        existing.setLicenseExpiryDate(request.getLicenseExpiryDate());
        existing.setPhone(request.getPhone());
        existing.setEmail(request.getEmail());
        existing.setStatus(request.getStatus());

        Driver saved = driverRepository.save(existing);

        if (request.getAssignedVehicleId() != null) {
            List<Vehicle> currentlyAssigned = vehicleRepository.findByDriverId(id);
            for (Vehicle cv : currentlyAssigned) {
                if (!cv.getId().equals(request.getAssignedVehicleId())) {
                    throw new ResourceConflictException(
                            "Driver '" + existing.getName() + "' is already assigned to vehicle '" + cv.getVehicleNumber() + "'."
                    );
                }
            }
            Vehicle targetVehicle = vehicleRepository.findById(request.getAssignedVehicleId()).orElse(null);
            if (targetVehicle != null) {
                targetVehicle.setDriver(saved);
                vehicleRepository.save(targetVehicle);
            }
        }

        List<Vehicle> assignedVehicles = vehicleRepository.findByDriverId(id);
        Vehicle assigned = assignedVehicles.isEmpty() ? null : assignedVehicles.get(0);

        return DriverResponse.fromEntity(saved, assigned);
    }

    @Override
    public DriverResponse removeDriverFile(Long id) {
        Driver existing = driverRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + id));

        cloudinaryService.deleteFileIfOwned(existing.getPublicId(), existing.getDocumentUrl());
        existing.setDocumentUrl(null);
        existing.setPublicId(null);
        Driver saved = driverRepository.save(existing);

        List<Vehicle> assignedVehicles = vehicleRepository.findByDriverId(id);
        Vehicle assigned = assignedVehicles.isEmpty() ? null : assignedVehicles.get(0);
        return DriverResponse.fromEntity(saved, assigned);
    }

    @Override
    public void deleteDriver(Long id) {
        Driver existing = driverRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with ID: " + id));

        List<Vehicle> assignedVehicles = vehicleRepository.findByDriverId(id);
        if (!assignedVehicles.isEmpty()) {
            throw new ResourceConflictException(
                    "Cannot delete driver '" + existing.getName()
                            + "' because they are assigned to vehicle '" + assignedVehicles.get(0).getVehicleNumber()
                            + "'. Unassign the driver first."
            );
        }

        cloudinaryService.deleteFileIfOwned(existing.getPublicId(), existing.getDocumentUrl());
        driverRepository.deleteById(id);
    }

    private Specification<Driver> buildSpecification(String search, String status) {
        Specification<Driver> spec = (root, query, cb) -> cb.conjunction();

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("All")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
        }

        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("licenseNumber")), pattern),
                    cb.like(cb.lower(root.get("phone")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern)
            ));
        }

        return spec;
    }

    private Map<Long, Vehicle> getAssignedVehicleMap() {
        return vehicleRepository.findAll().stream()
                .filter(v -> v.getDriver() != null)
                .collect(Collectors.toMap(
                        v -> v.getDriver().getId(),
                        v -> v,
                        (existing, replacement) -> existing
                ));
    }
}
