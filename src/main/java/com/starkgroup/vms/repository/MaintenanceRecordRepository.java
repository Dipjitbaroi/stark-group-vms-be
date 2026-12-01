package com.starkgroup.vms.repository;

import com.starkgroup.vms.domain.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long>, JpaSpecificationExecutor<MaintenanceRecord> {

    List<MaintenanceRecord> findByVehicleIdOrderByServiceDateDesc(Long vehicleId);

    List<MaintenanceRecord> findTop10ByOrderByServiceDateDesc();

    long countByStatusIgnoreCase(String status);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m")
    BigDecimal sumTotalCost();

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.vehicle.id = :vehicleId")
    BigDecimal sumTotalCostByVehicleId(Long vehicleId);

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle ORDER BY m.serviceDate DESC, m.id DESC")
    List<MaintenanceRecord> findAllWithVehicleOrderByServiceDateDesc();
}
