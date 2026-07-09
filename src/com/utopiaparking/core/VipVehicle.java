package com.utopiaparking.core;

public class VipVehicle extends Vehicle {
    
    public VipVehicle(String licensePlate, String ownerName) {
        super(licensePlate, ownerName);
    }

    @Override
    public double calculateHourlyRate() {
        return 15.0; // Premium VIP spot, valet included
    }

    @Override
    public String getVehicleType() {
        return "VIP Vehicle";
    }
}
