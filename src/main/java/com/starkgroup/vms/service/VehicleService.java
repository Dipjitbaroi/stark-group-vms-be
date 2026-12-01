package com.starkgroup.vms.service;

import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.dto.VehicleRequest;
import com.starkgroup.vms.dto.VehicleResponse;
import com.starkgroup.vms.dto.VehicleSummaryResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {

    VehicleResponse createVehicle(VehicleRequest request);

    default List<VehicleResponse> getAllVehicles() {
        return getAllVehicles(null, null, null, null);
    }

    List<VehicleResponse> getAllVehicles(String search, String status, String company, String type);

    PageResponse<VehicleResponse> getVehiclesPaginated(String search, String status, String company, String type, Long driverId, Pageable pageable);

    VehicleSummaryResponse getVehicleSummary();

    VehicleResponse getVehicleById(Long id);

    VehicleResponse updateVehicle(Long id, VehicleRequest request);

    VehicleResponse assignDriver(Long vehicleId, Long driverId);

    VehicleResponse unassignDriver(Long vehicleId);

    void deleteVehicle(Long id);
}
