package com.starkgroup.vms.repository;

import com.starkgroup.vms.domain.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    boolean existsByVehicleNumberIgnoreCase(String vehicleNumber);

    Optional<Vehicle> findByVehicleNumberIgnoreCase(String vehicleNumber);

    boolean existsByVehicleNumberIgnoreCaseAndIdNot(String vehicleNumber, Long id);

    long countByStatusIgnoreCase(String status);

    List<Vehicle> findByDriverId(Long driverId);

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.driver IS NOT NULL")
    long countVehiclesWithDriver();

    @Query("SELECT v FROM Vehicle v LEFT JOIN FETCH v.driver")
    List<Vehicle> findAllWithDriver();
}
