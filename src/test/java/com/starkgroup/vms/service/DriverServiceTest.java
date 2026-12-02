package com.starkgroup.vms.service;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.dto.DriverRequest;
import com.starkgroup.vms.dto.DriverResponse;
import com.starkgroup.vms.exception.DuplicateLicenseNumberException;
import com.starkgroup.vms.exception.ResourceConflictException;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.impl.DriverServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private DriverServiceImpl driverService;

    private Driver sampleDriver;
    private DriverRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleDriver = new Driver(1L, "James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(2), "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE");
        sampleRequest = new DriverRequest("James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(2), "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE");
    }

    @Test
    @DisplayName("Create driver succeeds when license number is unique")
    void createDriver_Success() {
        when(driverRepository.existsByLicenseNumberIgnoreCase("DL-STK-9011")).thenReturn(false);
        when(driverRepository.save(any(Driver.class))).thenAnswer(inv -> {
            Driver d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DriverResponse response = driverService.createDriver(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("James Rhodes");
        assertThat(response.getLicenseNumber()).isEqualTo("DL-STK-9011");
        verify(driverRepository).save(any(Driver.class));
    }

    @Test
    @DisplayName("Create driver fails when license number is duplicate")
    void createDriver_DuplicateLicense_ThrowsException() {
        when(driverRepository.existsByLicenseNumberIgnoreCase("DL-STK-9011")).thenReturn(true);

        assertThatThrownBy(() -> driverService.createDriver(sampleRequest))
                .isInstanceOf(DuplicateLicenseNumberException.class)
                .hasMessageContaining("DL-STK-9011");
    }

    @Test
    @DisplayName("Get available drivers returns unassigned active drivers")
    void getAvailableDrivers_ReturnsList() {
        when(driverRepository.findAvailableDrivers()).thenReturn(List.of(sampleDriver));

        List<DriverResponse> available = driverService.getAvailableDrivers();

        assertThat(available).hasSize(1);
        assertThat(available.get(0).getName()).isEqualTo("James Rhodes");
    }

    @Test
    @DisplayName("Get available drivers with search query delegates to searchAvailableDrivers")
    void getAvailableDriversWithSearch_ReturnsFilteredList() {
        when(driverRepository.searchAvailableDrivers("Rhodes")).thenReturn(List.of(sampleDriver));

        List<DriverResponse> available = driverService.getAvailableDrivers("  Rhodes  ");

        assertThat(available).hasSize(1);
        assertThat(available.get(0).getLicenseNumber()).isEqualTo("DL-STK-9011");
        verify(driverRepository).searchAvailableDrivers("Rhodes");
    }

    @Test
    @DisplayName("Delete driver throws ResourceConflictException when driver is assigned to a vehicle")
    void deleteDriver_AssignedToVehicle_ThrowsConflict() {
        Vehicle assignedVehicle = new Vehicle(10L, "STK-8421", "Stark Logistics", "Truck", "Volvo", "FH16", "Active", sampleDriver);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(vehicleRepository.findByDriverId(1L)).thenReturn(List.of(assignedVehicle));

        assertThatThrownBy(() -> driverService.deleteDriver(1L))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("assigned to vehicle 'STK-8421'");

        verify(driverRepository, never()).deleteById(anyLong());
        verify(cloudinaryService, never()).deleteFileIfOwned(any(), any());
    }

    @Test
    @DisplayName("Delete driver succeeds when driver is unassigned")
    void deleteDriver_Unassigned_Success() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(vehicleRepository.findByDriverId(1L)).thenReturn(List.of());

        driverService.deleteDriver(1L);

        verify(driverRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Update driver assigning to another vehicle while already assigned throws ResourceConflictException")
    void updateDriver_AlreadyAssignedToAnotherVehicle_ThrowsConflict() {
        Vehicle currentVehicle = new Vehicle(10L, "STK-8421", "Stark Logistics", "Truck", "Volvo", "FH16", "Active", sampleDriver);
        sampleRequest.setAssignedVehicleId(20L);

        when(driverRepository.findById(1L)).thenReturn(Optional.of(sampleDriver));
        when(driverRepository.existsByLicenseNumberIgnoreCaseAndIdNot("DL-STK-9011", 1L)).thenReturn(false);
        when(driverRepository.save(any(Driver.class))).thenReturn(sampleDriver);
        when(vehicleRepository.findByDriverId(1L)).thenReturn(List.of(currentVehicle));

        assertThatThrownBy(() -> driverService.updateDriver(1L, sampleRequest))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("already assigned to vehicle 'STK-8421'");
    }
}
