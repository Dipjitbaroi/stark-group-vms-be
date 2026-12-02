package com.starkgroup.vms.repository;

import com.starkgroup.vms.domain.VehicleDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, Long>, JpaSpecificationExecutor<VehicleDocument> {

    List<VehicleDocument> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId);

    boolean existsByVehicleId(Long vehicleId);

    List<VehicleDocument> findByExpiryDateBefore(LocalDate date);

    List<VehicleDocument> findByExpiryDateBetween(LocalDate start, LocalDate end);

    long countByExpiryDateBefore(LocalDate date);

    long countByExpiryDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT COUNT(d) FROM VehicleDocument d WHERE d.expiryDate IS NOT NULL AND d.expiryDate > :date")
    long countValidDocuments(@Param("date") LocalDate date);

    @Query("SELECT COUNT(d) FROM VehicleDocument d WHERE UPPER(d.documentType) = 'REGISTRATION' OR d.expiryDate IS NULL")
    long countPermanentDocuments();

    @Query("SELECT COUNT(d) FROM VehicleDocument d WHERE UPPER(d.documentType) <> 'REGISTRATION' AND d.expiryDate IS NOT NULL AND d.expiryDate < :today")
    long countExpiredNonRegistrationDocuments(@Param("today") LocalDate today);

    @Query("SELECT COUNT(d) FROM VehicleDocument d WHERE UPPER(d.documentType) <> 'REGISTRATION' AND d.expiryDate IS NOT NULL AND d.expiryDate >= :today AND d.expiryDate <= :threshold")
    long countExpiringSoonNonRegistrationDocuments(@Param("today") LocalDate today, @Param("threshold") LocalDate threshold);

    @Query("SELECT COUNT(d) FROM VehicleDocument d WHERE UPPER(d.documentType) <> 'REGISTRATION' AND d.expiryDate IS NOT NULL AND d.expiryDate > :threshold")
    long countValidNonRegistrationDocuments(@Param("threshold") LocalDate threshold);

    @Query("SELECT d FROM VehicleDocument d JOIN FETCH d.vehicle v ORDER BY d.createdAt DESC")
    List<VehicleDocument> findAllWithVehicle();

    @Query("SELECT d FROM VehicleDocument d JOIN FETCH d.vehicle v WHERE d.expiryDate IS NOT NULL AND d.expiryDate <= :threshold ORDER BY d.expiryDate ASC")
    List<VehicleDocument> findUrgentExpiringDocuments(@Param("threshold") LocalDate threshold);
}
