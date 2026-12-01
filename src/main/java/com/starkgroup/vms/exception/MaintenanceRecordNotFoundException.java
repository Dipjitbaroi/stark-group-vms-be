package com.starkgroup.vms.exception;

public class MaintenanceRecordNotFoundException extends RuntimeException {
    public MaintenanceRecordNotFoundException(String message) {
        super(message);
    }
}
