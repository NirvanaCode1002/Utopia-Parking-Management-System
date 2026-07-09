package com.utopiaparking.core;

public class MemberVehicle extends Vehicle {
    private String memberId;

    public MemberVehicle(String licensePlate, String ownerName, String memberId) {
        super(licensePlate, ownerName);
        this.memberId = memberId;
    }

    public String getMemberId() {
        return memberId;
    }

    @Override
    public double calculateHourlyRate() {
        return 3.0; // Priority members get $3 instead of $5
    }

    @Override
    public String getVehicleType() {
        return "Member Priority Vehicle";
    }
}
