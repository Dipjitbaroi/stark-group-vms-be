package com.starkgroup.vms.service;

import com.starkgroup.vms.dto.DriverRequest;
import com.starkgroup.vms.dto.DriverResponse;
import com.starkgroup.vms.dto.DriverSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DriverService {

    DriverResponse createDriver(DriverRequest request);

    DriverResponse createDriver(DriverRequest request, MultipartFile file);

    DriverResponse getDriverById(Long id);

    List<DriverResponse> getAllDrivers(String search, String status);

    PageResponse<DriverResponse> getDriversPaginated(String search, String status, Pageable pageable);

    List<DriverResponse> getAvailableDrivers();

    List<DriverResponse> getAvailableDrivers(String search);

    DriverSummaryResponse getDriverSummary();

    DriverResponse updateDriver(Long id, DriverRequest request);

    DriverResponse updateDriver(Long id, DriverRequest request, MultipartFile file);

    DriverResponse removeDriverFile(Long id);

    void deleteDriver(Long id);
}
