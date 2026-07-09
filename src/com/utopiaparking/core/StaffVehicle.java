package com.utopiaparking.core;

public class StaffVehicle extends Vehicle {
    private String employeeId;

    public StaffVehicle(String licensePlate, String ownerName, String employeeId) {
        super(licensePlate, ownerName);
        this.employeeId = employeeId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    @Override
    public double calculateHourlyRate() {
        return 1.0; // Heavily discounted rate for staff
    }

    @Override
    public String getVehicleType() {
        return "Staff Vehicle";
    }
}
