package com.utopiaparking.core;

public class RegularCar extends Vehicle {

    public RegularCar(String licensePlate, String ownerName) {
        super(licensePlate, ownerName);
    }

    @Override
    public double calculateHourlyRate() {
        return 5.0; // Standard $5/hour
    }

    @Override
    public String getVehicleType() {
        return "Regular Car";
    }
}
