package com.utopiaparking.core;

public class ElectricVehicle extends Vehicle {
    private int batteryChargeTime;

    public ElectricVehicle(String licensePlate, String ownerName, int batteryChargeTime) {
        super(licensePlate, ownerName);
        this.batteryChargeTime = batteryChargeTime;
    }

    @Override
    public double calculateHourlyRate() {
        return 7.0; // Higher rate to include charging
    }

    @Override
    public String getVehicleType() {
        return "Electric Vehicle";
    }

    public int getBatteryChargeTime() {
        return batteryChargeTime;
    }
}
