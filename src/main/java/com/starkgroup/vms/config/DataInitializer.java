package com.starkgroup.vms.config;

import com.starkgroup.vms.domain.Driver;
import com.starkgroup.vms.domain.MaintenanceRecord;
import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final boolean seedEnabled;

    public DataInitializer(
            VehicleRepository vehicleRepository,
            DriverRepository driverRepository,
            VehicleDocumentRepository documentRepository,
            MaintenanceRecordRepository maintenanceRepository,
            @Value("${vms.seed.enabled:true}") boolean seedEnabled) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            log.info("Database seeding is disabled (vms.seed.enabled=false).");
            return;
        }

        if (driverRepository.count() == 0) {
            log.info("Seeding initial fleet drivers...");
            List<Driver> drivers = List.of(
                    new Driver("James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(3), "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE"),
                    new Driver("Harold Hogan", "DL-STK-4420", LocalDate.now().plusMonths(6), "+1-555-0144", "happy.hogan@starkgroup.com", "ACTIVE"),
                    new Driver("Sam Wilson", "DL-STK-8821", LocalDate.now().plusYears(2), "+1-555-0188", "sam.wilson@starkgroup.com", "ACTIVE"),
                    new Driver("Maria Hill", "DL-STK-2234", LocalDate.now().minusDays(15), "+1-555-0122", "maria.hill@starkgroup.com", "INACTIVE")
            );
            driverRepository.saveAll(drivers);
        }

        if (vehicleRepository.count() == 0) {
            log.info("Seeding initial Stark Group corporate fleet vehicles into database...");

            List<Driver> allDrivers = driverRepository.findAll();
            Driver d1 = allDrivers.size() > 0 ? allDrivers.get(0) : null;
            Driver d2 = allDrivers.size() > 1 ? allDrivers.get(1) : null;
            Driver d3 = allDrivers.size() > 2 ? allDrivers.get(2) : null;

            Vehicle v1 = new Vehicle("STK-8421", "Stark Logistics", "Heavy Truck", "Volvo", "FH16 750", "Active");
            v1.setDriver(d1);
            Vehicle v2 = new Vehicle("STK-2104", "Stark Industries", "Cargo Van", "Mercedes-Benz", "Sprinter 314", "Active");
            v2.setDriver(d2);
            Vehicle v3 = new Vehicle("STK-9055", "Apex Fleet Corp", "SUV", "Toyota", "Land Cruiser 300", "Maintenance");
            v3.setDriver(d3);
            Vehicle v4 = new Vehicle("STK-3312", "Stark Logistics", "Pickup", "Ford", "F-150 Lightning", "Active");
            Vehicle v5 = new Vehicle("STK-5520", "Apex Fleet Corp", "Sedan", "Tesla", "Model 3 Performance", "Inactive");
            Vehicle v6 = new Vehicle("STK-7744", "Stark Industries", "Delivery Truck", "Isuzu", "N-Series NPR", "Active");
            Vehicle v7 = new Vehicle("STK-1198", "Stark Logistics", "Heavy Hauler", "Scania", "R 500 V8", "Inactive");

            vehicleRepository.saveAll(List.of(v1, v2, v3, v4, v5, v6, v7));
            log.info("Seeded 7 fleet vehicles successfully.");

            // Add sample documents
            LocalDate today = LocalDate.now();
            List<VehicleDocument> docs = List.of(
                    new VehicleDocument(v1, "REGISTRATION", "REG-8421-2025", "https://res.cloudinary.com/stark-vms/image/upload/v1/sample/reg1.pdf", "vms/sample/reg1", today.minusMonths(6), today.plusMonths(6), "Official Department of Motor Vehicles registration"),
                    new VehicleDocument(v1, "INSURANCE", "POL-9928-VLVO", "https://res.cloudinary.com/stark-vms/image/upload/v1/sample/ins1.pdf", "vms/sample/ins1", today.minusMonths(11), today.plusDays(15), "Commercial fleet insurance policy - EXPIRING SOON"),
                    new VehicleDocument(v2, "TAX_TOKEN", "TAX-2104-2026", "https://res.cloudinary.com/stark-vms/image/upload/v1/sample/tax1.pdf", "vms/sample/tax1", today.minusMonths(8), today.plusMonths(4), "Annual municipal commercial road tax token"),
                    new VehicleDocument(v3, "FITNESS_CERTIFICATE", "FIT-9055-EXP", "https://res.cloudinary.com/stark-vms/image/upload/v1/sample/fit1.pdf", "vms/sample/fit1", today.minusYears(1), today.minusDays(5), "Annual fitness inspection cert - EXPIRED")
            );
            documentRepository.saveAll(docs);

            // Add sample maintenance
            List<MaintenanceRecord> records = List.of(
                    new MaintenanceRecord(v1, today.minusMonths(2), "Scheduled Service", new BigDecimal("1250.00"), "Volvo Fleet Care New York", "Replaced synthetic engine oil, oil filters, and DEF filter", "COMPLETED"),
                    new MaintenanceRecord(v1, today.minusDays(10), "Brake Inspection & Pad Replacement", new BigDecimal("850.00"), "Brembo Commercial Center", "Replaced rear brake pads and tested pneumatic lines", "COMPLETED"),
                    new MaintenanceRecord(v3, today.minusDays(1), "Engine Diagnostics & Turbo Overhaul", new BigDecimal("3200.00"), "Apex Precision Auto", "Vehicle undergoing full engine diagnostics and turbocharger service", "IN_PROGRESS")
            );
            maintenanceRepository.saveAll(records);
            log.info("Seeded fleet documents and maintenance records.");
        }
    }
}
