package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.MaintenanceRecord;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.dto.DashboardSummaryResponse;
import com.starkgroup.vms.dto.DashboardSummaryResponse.CategoryBreakdownItem;
import com.starkgroup.vms.dto.DashboardSummaryResponse.CategoryCostBreakdownItem;
import com.starkgroup.vms.dto.DashboardSummaryResponse.DocumentTypeBreakdownItem;
import com.starkgroup.vms.dto.DashboardSummaryResponse.MonthlyMaintenanceStat;
import com.starkgroup.vms.dto.DashboardSummaryResponse.VehicleCostStat;
import com.starkgroup.vms.dto.DriverResponse;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter MONTH_KEY_FMT = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter MONTH_LABEL_FMT = DateTimeFormatter.ofPattern("MMM yy", Locale.ENGLISH);

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;

    public DashboardServiceImpl(VehicleRepository vehicleRepository,
                                DriverRepository driverRepository,
                                VehicleDocumentRepository documentRepository,
                                MaintenanceRecordRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    @Override
    public DashboardSummaryResponse getDashboardSummary() {
        return getDashboardSummary(6);
    }

    @Override
    public DashboardSummaryResponse getDashboardSummary(int months) {
        int windowMonths = Math.max(1, Math.min(24, months));
        DashboardSummaryResponse summary = new DashboardSummaryResponse();

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);

        List<Vehicle> vehicles = vehicleRepository.findAllWithDriver();
        List<Driver> drivers = driverRepository.findAll();
        List<VehicleDocument> documents = documentRepository.findAllWithVehicle();
        List<MaintenanceRecord> maintenanceRecords = maintenanceRepository.findAllWithVehicleOrderByServiceDateDesc();

        populateVehicleMetrics(summary, vehicles);
        populateDriverMetrics(summary, vehicles, drivers, today, in30Days);
        populateDocumentMetrics(summary, documents, today, in30Days);
        populateMaintenanceMetrics(summary, maintenanceRecords, windowMonths);

        return summary;
    }

    private void populateVehicleMetrics(DashboardSummaryResponse summary, List<Vehicle> vehicles) {
        long active = 0;
        long maintenance = 0;
        long inactive = 0;

        Map<String, long[]> companyMap = new LinkedHashMap<>();
        Map<String, long[]> typeMap = new LinkedHashMap<>();

        for (Vehicle v : vehicles) {
            String status = v.getStatus() != null ? v.getStatus().trim().toLowerCase() : "";
            int statusBucket;
            if ("active".equals(status)) {
                active++;
                statusBucket = 1;
            } else if ("maintenance".equals(status) || "under maintenance".equals(status)) {
                maintenance++;
                statusBucket = 2;
            } else {
                inactive++;
                statusBucket = 3;
            }

            String company = (v.getCompany() != null && !v.getCompany().isBlank()) ? v.getCompany().trim() : "Unassigned";
            long[] compCounts = companyMap.computeIfAbsent(company, k -> new long[4]);
            compCounts[0]++;
            compCounts[statusBucket]++;

            String type = (v.getType() != null && !v.getType().isBlank()) ? v.getType().trim() : "Other";
            long[] typeCounts = typeMap.computeIfAbsent(type, k -> new long[4]);
            typeCounts[0]++;
            typeCounts[statusBucket]++;
        }

        summary.setTotalVehicles(vehicles.size());
        summary.setActiveVehicles(active);
        summary.setMaintenanceVehicles(maintenance);
        summary.setInactiveVehicles(inactive);

        summary.setVehiclesByCompany(toSortedBreakdowns(companyMap));
        summary.setVehiclesByType(toSortedBreakdowns(typeMap));
    }

    private List<CategoryBreakdownItem> toSortedBreakdowns(Map<String, long[]> map) {
        return map.entrySet().stream()
                .map(e -> new CategoryBreakdownItem(
                        e.getKey(),
                        e.getValue()[0],
                        e.getValue()[1],
                        e.getValue()[2],
                        e.getValue()[3]
                ))
                .sorted(Comparator.comparingLong(CategoryBreakdownItem::getTotal).reversed())
                .toList();
    }

    private void populateDriverMetrics(DashboardSummaryResponse summary,
                                       List<Vehicle> vehicles,
                                       List<Driver> drivers,
                                       LocalDate today,
                                       LocalDate in30Days) {
        Map<Long, Vehicle> driverToVehicle = new HashMap<>();
        for (Vehicle v : vehicles) {
            if (v.getDriver() != null && v.getDriver().getId() != null) {
                driverToVehicle.putIfAbsent(v.getDriver().getId(), v);
            }
        }

        long activeDrivers = 0;
        long expiredLicenses = 0;
        long expiringSoonLicenses = 0;
        List<DriverResponse> expiringDrivers = new ArrayList<>();

        for (Driver d : drivers) {
            if ("active".equalsIgnoreCase(d.getStatus())) {
                activeDrivers++;
            }
            LocalDate expiry = d.getLicenseExpiryDate();
            if (expiry != null) {
                if (expiry.isBefore(today)) {
                    expiredLicenses++;
                    expiringDrivers.add(DriverResponse.fromEntity(d, driverToVehicle.get(d.getId())));
                } else if (!expiry.isAfter(in30Days)) {
                    expiringSoonLicenses++;
                    expiringDrivers.add(DriverResponse.fromEntity(d, driverToVehicle.get(d.getId())));
                }
            }
        }

        expiringDrivers.sort(Comparator.comparing(
                DriverResponse::getLicenseExpiryDate,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        long assignedCount = driverToVehicle.size();
        summary.setTotalDrivers(drivers.size());
        summary.setActiveDrivers(activeDrivers);
        summary.setAssignedDrivers(assignedCount);
        summary.setUnassignedDrivers(Math.max(0, drivers.size() - assignedCount));
        summary.setExpiredDriverLicensesCount(expiredLicenses);
        summary.setExpiringSoonDriverLicensesCount(expiringSoonLicenses);
        summary.setExpiringDrivers(expiringDrivers.stream().limit(10).toList());
    }

    private void populateDocumentMetrics(DashboardSummaryResponse summary,
                                         List<VehicleDocument> documents,
                                         LocalDate today,
                                         LocalDate in30Days) {
        long expired = 0;
        long expiringSoon = 0;
        long valid = 0;
        long permanent = 0;

        Map<String, long[]> byType = new LinkedHashMap<>();
        List<VehicleDocument> urgentList = new ArrayList<>();

        for (VehicleDocument doc : documents) {
            String type = (doc.getDocumentType() != null && !doc.getDocumentType().isBlank())
                    ? doc.getDocumentType().trim()
                    : "OTHER";
            // [0]=total, [1]=valid, [2]=expiringSoon, [3]=expired, [4]=permanent
            long[] counts = byType.computeIfAbsent(type, k -> new long[5]);
            counts[0]++;

            LocalDate expiry = doc.getExpiryDate();
            if (expiry == null) {
                permanent++;
                counts[4]++;
            } else if (expiry.isBefore(today)) {
                expired++;
                counts[3]++;
                urgentList.add(doc);
            } else if (!expiry.isAfter(in30Days)) {
                expiringSoon++;
                counts[2]++;
                urgentList.add(doc);
            } else {
                valid++;
                counts[1]++;
            }
        }

        urgentList.sort(Comparator.comparing(
                VehicleDocument::getExpiryDate,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        summary.setTotalDocuments(documents.size());
        summary.setExpiredDocumentsCount(expired);
        summary.setExpiringSoonDocumentsCount(expiringSoon);
        summary.setValidDocumentsCount(valid);
        summary.setPermanentDocumentsCount(permanent);

        summary.setDocumentsByType(byType.entrySet().stream()
                .map(e -> new DocumentTypeBreakdownItem(
                        e.getKey(),
                        e.getValue()[0],
                        e.getValue()[1],
                        e.getValue()[2],
                        e.getValue()[3],
                        e.getValue()[4]
                ))
                .sorted(Comparator.comparingLong(DocumentTypeBreakdownItem::getTotal).reversed())
                .toList());

        summary.setUrgentDocuments(urgentList.stream()
                .limit(15)
                .map(VehicleDocumentResponse::fromEntity)
                .toList());
    }

    private void populateMaintenanceMetrics(DashboardSummaryResponse summary,
                                            List<MaintenanceRecord> records,
                                            int windowMonths) {
        long completed = 0;
        long inProgress = 0;
        long scheduled = 0;
        BigDecimal totalCost = BigDecimal.ZERO;

        YearMonth currentMonth = YearMonth.now();
        YearMonth startMonth = currentMonth.minusMonths(windowMonths - 1L);
        Map<String, MonthlyBucket> monthlyMap = new LinkedHashMap<>();
        for (int i = 0; i < windowMonths; i++) {
            YearMonth ym = startMonth.plusMonths(i);
            String key = ym.format(MONTH_KEY_FMT);
            String label = ym.format(MONTH_LABEL_FMT);
            monthlyMap.put(key, new MonthlyBucket(key, label));
        }

        Map<Long, VehicleCostBucket> vehicleCostMap = new HashMap<>();
        Map<String, CostBucket> typeCostMap = new LinkedHashMap<>();

        for (MaintenanceRecord m : records) {
            BigDecimal cost = m.getCost() != null ? m.getCost() : BigDecimal.ZERO;
            totalCost = totalCost.add(cost);

            String status = m.getStatus() != null ? m.getStatus().trim().toUpperCase() : "COMPLETED";
            boolean isCompleted = "COMPLETED".equals(status);
            boolean isInProgress = "IN_PROGRESS".equals(status);
            boolean isScheduled = "SCHEDULED".equals(status);

            if (isCompleted) completed++;
            else if (isInProgress) inProgress++;
            else if (isScheduled) scheduled++;

            if (m.getServiceDate() != null) {
                YearMonth ym = YearMonth.from(m.getServiceDate());
                MonthlyBucket bucket = monthlyMap.get(ym.format(MONTH_KEY_FMT));
                if (bucket != null) {
                    bucket.jobCount++;
                    bucket.totalCost = bucket.totalCost.add(cost);
                    if (isCompleted) bucket.completedCount++;
                    else if (isInProgress) bucket.inProgressCount++;
                    else if (isScheduled) bucket.scheduledCount++;
                }
            }

            Vehicle v = m.getVehicle();
            if (v != null && v.getId() != null) {
                VehicleCostBucket vBucket = vehicleCostMap.computeIfAbsent(v.getId(), id -> new VehicleCostBucket(
                        v.getId(),
                        v.getVehicleNumber(),
                        ((v.getBrand() != null ? v.getBrand() : "") + " " + (v.getModel() != null ? v.getModel() : "")).trim(),
                        v.getCompany()
                ));
                vBucket.jobCount++;
                vBucket.totalCost = vBucket.totalCost.add(cost);
            }

            String type = (m.getMaintenanceType() != null && !m.getMaintenanceType().isBlank())
                    ? m.getMaintenanceType().trim()
                    : "Other Service";
            CostBucket tBucket = typeCostMap.computeIfAbsent(type, CostBucket::new);
            tBucket.count++;
            tBucket.totalCost = tBucket.totalCost.add(cost);
        }

        long totalJobs = records.size();
        BigDecimal avgCost = totalJobs > 0
                ? totalCost.divide(BigDecimal.valueOf(totalJobs), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        summary.setTotalMaintenanceJobs(totalJobs);
        summary.setCompletedMaintenanceCount(completed);
        summary.setInProgressMaintenanceCount(inProgress);
        summary.setScheduledMaintenanceCount(scheduled);
        summary.setTotalMaintenanceCost(totalCost);
        summary.setAverageMaintenanceCost(avgCost);

        summary.setMonthlyMaintenanceStats(monthlyMap.values().stream()
                .map(b -> new MonthlyMaintenanceStat(
                        b.monthKey, b.monthLabel, b.jobCount, b.totalCost,
                        b.completedCount, b.inProgressCount, b.scheduledCount))
                .toList());

        summary.setTopMaintenanceVehicles(vehicleCostMap.values().stream()
                .map(b -> new VehicleCostStat(b.vehicleId, b.vehicleNumber, b.brandModel, b.company, b.jobCount, b.totalCost))
                .sorted(Comparator.comparing(VehicleCostStat::getTotalCost).reversed())
                .limit(8)
                .toList());

        summary.setMaintenanceByType(typeCostMap.values().stream()
                .map(b -> new CategoryCostBreakdownItem(b.label, b.count, b.totalCost))
                .sorted(Comparator.comparing(CategoryCostBreakdownItem::getTotalCost).reversed())
                .limit(8)
                .toList());

        summary.setRecentMaintenance(records.stream()
                .limit(10)
                .map(MaintenanceRecordResponse::fromEntity)
                .toList());
    }

    private static final class MonthlyBucket {
        final String monthKey;
        final String monthLabel;
        long jobCount = 0;
        BigDecimal totalCost = BigDecimal.ZERO;
        long completedCount = 0;
        long inProgressCount = 0;
        long scheduledCount = 0;

        MonthlyBucket(String monthKey, String monthLabel) {
            this.monthKey = monthKey;
            this.monthLabel = monthLabel;
        }
    }

    private static final class VehicleCostBucket {
        final Long vehicleId;
        final String vehicleNumber;
        final String brandModel;
        final String company;
        long jobCount = 0;
        BigDecimal totalCost = BigDecimal.ZERO;

        VehicleCostBucket(Long vehicleId, String vehicleNumber, String brandModel, String company) {
            this.vehicleId = vehicleId;
            this.vehicleNumber = vehicleNumber;
            this.brandModel = brandModel;
            this.company = company;
        }
    }

    private static final class CostBucket {
        final String label;
        long count = 0;
        BigDecimal totalCost = BigDecimal.ZERO;

        CostBucket(String label) {
            this.label = label;
        }
    }
}
