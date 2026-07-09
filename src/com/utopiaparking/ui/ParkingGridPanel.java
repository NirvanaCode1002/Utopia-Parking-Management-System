package com.utopiaparking.ui;

import com.utopiaparking.services.ParkingManager;

import javax.swing.*;
import java.awt.*;

public class ParkingGridPanel extends JPanel {
    
    private ParkingManager parkingManager;
    private JLabel[] spotLabels;
    private final Color freeColor = new Color(46, 204, 113); // Soft Green
    private final Color occupiedColor = new Color(231, 76, 60); // Soft Red
    private final Color priorityColor = new Color(241, 196, 15); // Gold
    private final Color reservedColor = new Color(243, 156, 18); // Bright Orange/Yellow

    public ParkingGridPanel(ParkingManager manager) {
        this.parkingManager = manager;
        int cap = parkingManager.getCapacity();
        
        setLayout(new GridLayout(4, 5, 10, 10)); // 20 spots = 4x5 grid
        setBackground(new Color(30, 30, 30));
        
        spotLabels = new JLabel[cap];
        
        for (int i = 0; i < cap; i++) {
            JLabel lbl = new JLabel("Spot " + (i + 1), SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(Color.WHITE);
            
            if (i < ParkingManager.PRIORITY_ZONE_COUNT) {
                lbl.setBackground(priorityColor);
                lbl.setText("VIP " + (i + 1));
            } else {
                lbl.setBackground(freeColor);
            }
            
            lbl.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            spotLabels[i] = lbl;
            add(lbl);
        }
    }

    public void refreshGrid() {
        boolean[] spots = parkingManager.getSpotsStatus();
        java.util.Map<Integer, String> reserved = parkingManager.getReservedSpots();

        for (int i = 0; i < spots.length; i++) {
            if (spots[i]) {
                spotLabels[i].setBackground(occupiedColor);
                spotLabels[i].setText("Occupied");
            } else if (reserved.containsKey(i)) {
                spotLabels[i].setBackground(reservedColor);
                spotLabels[i].setText("Reserved!");
            } else {
                if (i < ParkingManager.PRIORITY_ZONE_COUNT) {
                    spotLabels[i].setBackground(priorityColor);
                    spotLabels[i].setText("VIP " + (i + 1));
                } else {
                    spotLabels[i].setBackground(freeColor);
                    spotLabels[i].setText("Spot " + (i + 1));
                }
            }
        }
    }
}
