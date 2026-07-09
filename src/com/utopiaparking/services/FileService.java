package com.utopiaparking.services;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileService {

    private static final String RECEIPT_FILE = "parking_receipts.txt";

    public static synchronized void saveReceipt(String ticketId, String licensePlate, String vehicleType, double feePaid, LocalDateTime loginTime, LocalDateTime logoutTime) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECEIPT_FILE, true))) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String startStr = loginTime.format(dtf);
            String endStr = logoutTime.format(dtf);

            writer.write(String.format("Ticket: %s | License: %s | Type: %s | Login: %s | Logout: %s | Paid: $%.2f%n",
                    ticketId, licensePlate, vehicleType, startStr, endStr, feePaid));

        } catch (IOException e) {
            System.err.println("Error saving receipt to file: " + e.getMessage());
        }
    }
}
