package com.starkgroup.vms.repository;

import com.starkgroup.vms.domain.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);

    Optional<Driver> findByLicenseNumberIgnoreCase(String licenseNumber);

    boolean existsByLicenseNumberIgnoreCaseAndIdNot(String licenseNumber, Long id);

    List<Driver> findByStatusIgnoreCase(String status);

    long countByStatusIgnoreCase(String status);

    @Query("SELECT d FROM Driver d WHERE d.status = 'ACTIVE' AND d.id NOT IN (SELECT v.driver.id FROM Vehicle v WHERE v.driver IS NOT NULL)")
    List<Driver> findAvailableDrivers();
}
