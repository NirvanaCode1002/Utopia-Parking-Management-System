package com.utopiaparking.services;

import com.utopiaparking.core.Ticket;
import com.utopiaparking.core.Vehicle;
import com.utopiaparking.exceptions.InvalidTicketException;
import com.utopiaparking.exceptions.LotFullException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ParkingManager {
    
    private int capacity;
    private boolean[] spots; // true if occupied, false if empty
    private Map<Integer, String> reservedSpots; // spotIndex -> memberId
    private Map<String, Ticket> activeTickets;
    private Map<String, Integer> ticketToSpotMap;
    private EventSimulator currentEventSimulator;
    private double totalRevenue = 0.0;
    
    // Spots 0 to 4 are Priority VIP slots (Indices 0, 1, 2, 3, 4)
    public static final int PRIORITY_ZONE_COUNT = 5;

    public ParkingManager(int capacity) {
        this.capacity = capacity;
        this.activeTickets = new HashMap<>();
        this.ticketToSpotMap = new HashMap<>();
        this.reservedSpots = new HashMap<>();
        this.spots = new boolean[capacity]; // indexes 0 to capacity-1
    }

    public void setEventSimulator(EventSimulator simulator) {
        this.currentEventSimulator = simulator;
    }

    public int getAvailableSpots() {
        return capacity - activeTickets.size();
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean[] getSpotsStatus() {
        return spots;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public Map<Integer, String> getReservedSpots() {
        return reservedSpots;
    }

    public int reserveSmartSpot(String memberId) throws LotFullException {
        // Find an empty priority spot if available, otherwise any spot
        int targetSpot = -1;
        for (int i = 0; i < capacity; i++) {
            if (!spots[i] && !reservedSpots.containsKey(i)) {
                targetSpot = i;
                break; // Grabs the first available (which will prioritize 0-4 naturally if empty)
            }
        }
        
        if (targetSpot == -1) {
            throw new LotFullException("Cannot reserve, lot is entirely full or booked!");
        }
        
        reservedSpots.put(targetSpot, memberId);
        return targetSpot;
    }

    public Ticket parkVehicle(Vehicle vehicle) throws LotFullException {
        if (activeTickets.size() >= capacity) {
            throw new LotFullException("The parking lot is full! Currently at " + capacity + " capacity.");
        }

        boolean isMember = (vehicle instanceof com.utopiaparking.core.MemberVehicle);
        String memberId = isMember ? ((com.utopiaparking.core.MemberVehicle)vehicle).getMemberId() : null;

        int targetSpotIndex = -1;

        // 1. If it's a member, check if they have a reservation
        if (isMember) {
            for (Map.Entry<Integer, String> entry : reservedSpots.entrySet()) {
                if (entry.getValue().equals(memberId)) {
                    targetSpotIndex = entry.getKey();
                    reservedSpots.remove(targetSpotIndex); // Claim reservation
                    break;
                }
            }
        }

        // 2. If no reservation found, find an empty logical spot
        if (targetSpotIndex == -1) {
            int startIndex = isMember ? 0 : PRIORITY_ZONE_COUNT; // Non-members cannot park in 0-4
            
            for (int i = startIndex; i < capacity; i++) {
                if (!spots[i] && !reservedSpots.containsKey(i)) {
                    targetSpotIndex = i;
                    break;
                }
            }
        }

        if (targetSpotIndex == -1) {
            if (!isMember) {
                 throw new LotFullException("No Regular slots available! Priority zones are strictly for Members.");
            } else {
                 throw new LotFullException("Critical Failure: No slots available.");
            }
        }

        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        
        spots[targetSpotIndex] = true;
        String location = "Spot " + (targetSpotIndex + 1);
        
        vehicle.park(location);
        Ticket ticket = new Ticket(ticketId, vehicle);
        activeTickets.put(ticketId, ticket);
        ticketToSpotMap.put(ticketId, targetSpotIndex);
        
        return ticket;
    }

    public CheckoutResult removeVehicle(String ticketId) throws InvalidTicketException {
        if (!activeTickets.containsKey(ticketId)) {
            throw new InvalidTicketException("Ticket ID " + ticketId + " is invalid or has already been checked out.");
        }

        Ticket ticket = activeTickets.remove(ticketId);
        int spotIndex = ticketToSpotMap.remove(ticketId);
        spots[spotIndex] = false; // Free the visual spot

        Vehicle vehicle = ticket.getVehicle();
        vehicle.unpark();

        // Calculate time parked
        LocalDateTime entryTime = ticket.getEntryTime();
        LocalDateTime exitTime = LocalDateTime.now();
        
        // Mocking: Assume every 10 seconds of real-time is 1 hour of simulation time to see fee differences easily
        long secondsParked = Duration.between(entryTime, exitTime).getSeconds();
        double simulatedHours = Math.max(1, secondsParked / 10.0); // Minimum 1 hour

        // Dynamic Method Dispatch: calculateHourlyRate() depends on the specific subclass of Vehicle
        double baseRate = vehicle.calculateHourlyRate();
        
        // Apply Event Multiplier
        int multiplier = (currentEventSimulator != null) ? currentEventSimulator.getEventMultiplier() : 1;
        
        double totalFee = baseRate * simulatedHours * multiplier;
        totalRevenue += totalFee;

        // File handling: save receipt
        FileService.saveReceipt(ticketId, vehicle.getLicensePlate(), vehicle.getVehicleType(), totalFee, entryTime, exitTime);

        return new CheckoutResult(totalFee, entryTime, exitTime);
    }
    
    public static class CheckoutResult {
        public double fee;
        public LocalDateTime loginTime;
        public LocalDateTime logoutTime;
        public CheckoutResult(double f, LocalDateTime start, LocalDateTime end) { fee = f; loginTime = start; logoutTime = end; }
    }
}
