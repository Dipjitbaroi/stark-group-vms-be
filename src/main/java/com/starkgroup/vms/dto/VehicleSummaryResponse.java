package com.starkgroup.vms.dto;

public record VehicleSummaryResponse(
        long totalVehicles,
        long activeVehicles,
        long maintenanceVehicles,
        long inactiveVehicles
) {
}
