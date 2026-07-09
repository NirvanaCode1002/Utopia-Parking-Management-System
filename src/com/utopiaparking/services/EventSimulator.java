package com.utopiaparking.services;

import java.util.Random;

public class EventSimulator extends Thread {
    
    private boolean running = true;
    private String currentEvent = "No Event";
    private int eventMultiplier = 1;

    public interface EventTriggerListener {
        void onEventTriggered(String eventName, int multiplier);
        void onCctvUpdate(String message);
    }
    
    private EventTriggerListener listener;

    public EventSimulator(EventTriggerListener listener) {
        this.listener = listener;
    }

    public String getCurrentEvent() {
        return currentEvent;
    }

    public int getEventMultiplier() {
        return eventMultiplier;
    }

    public void stopSimulator() {
        running = false;
    }

    @Override
    public void run() {
        String[] possibleEvents = {
            "Rock Concert Nearby",
            "Local Carnival",
            "Heavy Rain",
            "No Event",
            "VIP Conference"
        };
        Random rand = new Random();

        while (running) {
            try {
                // Change event every 10-20 seconds for simulation purposes
                Thread.sleep(10000 + rand.nextInt(10000));
                
                int eventIndex = rand.nextInt(possibleEvents.length);
                currentEvent = possibleEvents[eventIndex];
                
                // Adjust multiplier based on event
                if (currentEvent.equals("No Event")) {
                    eventMultiplier = 1;
                } else if (currentEvent.equals("Rock Concert Nearby") || currentEvent.equals("VIP Conference")) {
                    eventMultiplier = 2; // Surge pricing
                } else if (currentEvent.equals("Heavy Rain")) {
                    eventMultiplier = 1; // Maybe lower it, but keep 1 for now
                } else {
                    eventMultiplier = 1;
                }

                if (listener != null) {
                    listener.onEventTriggered(currentEvent, eventMultiplier);
                    
                    // Random CCTV messages
                    String[] cctvLogs = {
                        "[CCTV-CAM-1] Sector A looking clear.",
                        "[CCTV-CAM-2] Suspicious person near EV station, guard dispatched.",
                        "[CCTV-CAM-3] Stray dog spotted near entrance.",
                        "[CCTV-CAM-4] VIP spotted, initiating protocol.",
                        "[CCTV-CAM-1] All systems operational."
                    };
                    listener.onCctvUpdate(cctvLogs[rand.nextInt(cctvLogs.length)]);
                }

            } catch (InterruptedException e) {
                System.out.println("Event Simulator Thread interrupted.");
                break;
            }
        }
    }
}
