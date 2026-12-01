package com.starkgroup.vms.dto;

public record DriverSummaryResponse(
        long totalDrivers,
        long activeDrivers,
        long assignedDrivers,
        long unassignedDrivers,
        long expiredLicenses,
        long expiringSoonLicenses
) {
}
