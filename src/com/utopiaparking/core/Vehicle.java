package com.utopiaparking.core;

public abstract class Vehicle implements Parkable {
    private String licensePlate;
    private String ownerName;
    private boolean currentlyParked;
    private String parkLocation;

    public Vehicle(String licensePlate, String ownerName) {
        this.licensePlate = licensePlate;
        this.ownerName = ownerName;
        this.currentlyParked = false;
        this.parkLocation = "None";
    }

    public String getLicensePlate() { return licensePlate; }
    public String getOwnerName() { return ownerName; }
    public String getParkLocation() { return parkLocation; }

    @Override
    public void park(String location) {
        this.currentlyParked = true;
        this.parkLocation = location;
    }

    @Override
    public void unpark() {
        this.currentlyParked = false;
        this.parkLocation = "None";
    }

    @Override
    public boolean isParked() {
        return currentlyParked;
    }

    // Dynamic Method Dispatch target
    public abstract double calculateHourlyRate();
    public abstract String getVehicleType();
}
