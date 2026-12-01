package com.starkgroup.vms.repository;

import com.starkgroup.vms.domain.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);

    Optional<Driver> findByLicenseNumberIgnoreCase(String licenseNumber);

    boolean existsByLicenseNumberIgnoreCaseAndIdNot(String licenseNumber, Long id);

    List<Driver> findByStatusIgnoreCase(String status);

    long countByStatusIgnoreCase(String status);

    @Query("SELECT COUNT(d) FROM Driver d WHERE d.licenseExpiryDate IS NOT NULL AND d.licenseExpiryDate < :today")
    long countExpiredLicenses(@Param("today") LocalDate today);

    @Query("SELECT COUNT(d) FROM Driver d WHERE d.licenseExpiryDate IS NOT NULL AND d.licenseExpiryDate >= :today AND d.licenseExpiryDate <= :threshold")
    long countExpiringSoonLicenses(@Param("today") LocalDate today, @Param("threshold") LocalDate threshold);

    @Query("SELECT d FROM Driver d WHERE UPPER(d.status) = 'ACTIVE' AND d.id NOT IN (SELECT v.driver.id FROM Vehicle v WHERE v.driver IS NOT NULL) ORDER BY d.name ASC")
    List<Driver> findAvailableDrivers();

    @Query("SELECT d FROM Driver d WHERE UPPER(d.status) = 'ACTIVE' " +
            "AND d.id NOT IN (SELECT v.driver.id FROM Vehicle v WHERE v.driver IS NOT NULL) " +
            "AND (LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(d.licenseNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(d.phone) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR (d.email IS NOT NULL AND LOWER(d.email) LIKE LOWER(CONCAT('%', :search, '%')))) " +
            "ORDER BY d.name ASC")
    List<Driver> searchAvailableDrivers(@Param("search") String search);
}
