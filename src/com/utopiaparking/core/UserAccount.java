package com.utopiaparking.core;

public class UserAccount {
    private String memberId;
    private String fullName;
    private String phoneNumber;
    private String defaultLicensePlate;

    public UserAccount(String memberId, String fullName, String phoneNumber, String defaultLicensePlate) {
        this.memberId = memberId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.defaultLicensePlate = defaultLicensePlate;
    }

    public String getMemberId() { return memberId; }
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDefaultLicensePlate() { return defaultLicensePlate; }
}
