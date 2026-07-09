package com.utopiaparking.ui;

import com.utopiaparking.core.Ticket;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class DigitalTicketView extends JDialog {

    public DigitalTicketView(JFrame parent, Ticket ticket, String extraMsg) {
        super(parent, "Digital Parking Ticket", true);
        setSize(320, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        setUndecorated(true);

        JPanel ticketPanel = new JPanel();
        ticketPanel.setLayout(new BoxLayout(ticketPanel, BoxLayout.Y_AXIS));
        ticketPanel.setBackground(new Color(253, 246, 227)); // Off-white receipt paper
        ticketPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.DARK_GRAY, 3),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Header
        JLabel header = new JLabel("GRAND UTOPIA HUB");
        header.setFont(new Font("Monospaced", Font.BOLD, 22));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.setForeground(Color.BLACK);

        JLabel subHeader = new JLabel("--- Official Ticket ---");
        subHeader.setFont(new Font("Monospaced", Font.PLAIN, 14));
        subHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        subHeader.setForeground(Color.DARK_GRAY);

        // Body
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");
        String timeStr = ticket.getEntryTime().format(dtf);

        ticketPanel.add(header);
        ticketPanel.add(subHeader);
        ticketPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        ticketPanel.add(createRow("Ticket ID:", ticket.getTicketId()));
        ticketPanel.add(createRow("Vehicle:", ticket.getVehicle().getVehicleType()));
        ticketPanel.add(createRow("License:", ticket.getVehicle().getLicensePlate()));
        ticketPanel.add(createRow("Owner:", ticket.getVehicle().getOwnerName()));
        ticketPanel.add(createRow("Location:", ticket.getVehicle().getParkLocation()));
        ticketPanel.add(createRow("Time:", timeStr));
        
        if (extraMsg != null && !extraMsg.isEmpty()) {
            ticketPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            JLabel lblMsg = new JLabel("<html><center>" + extraMsg + "</center></html>");
            lblMsg.setFont(new Font("Monospaced", Font.BOLD, 14));
            lblMsg.setForeground(new Color(200, 50, 50));
            lblMsg.setAlignmentX(Component.CENTER_ALIGNMENT);
            ticketPanel.add(lblMsg);
        }

        ticketPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        JLabel footer = new JLabel("*** KEEP VISIBLE ON DASH ***");
        footer.setFont(new Font("Monospaced", Font.BOLD, 14));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        footer.setForeground(Color.BLACK);
        ticketPanel.add(footer);

        add(ticketPanel, BorderLayout.CENTER);

        // Close Button
        JButton btnClose = new JButton("Take Ticket");
        btnClose.setBackground(new Color(46, 204, 113));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnClose.setFocusPainted(false);
        btnClose.addActionListener(e -> dispose());
        add(btnClose, BorderLayout.SOUTH);
    }

    private JPanel createRow(String key, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(253, 246, 227));
        
        JLabel lblKey = new JLabel(key);
        lblKey.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblKey.setForeground(Color.BLACK);
        
        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Monospaced", Font.PLAIN, 14));
        lblVal.setForeground(Color.BLACK);
        
        row.add(lblKey, BorderLayout.WEST);
        row.add(lblVal, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(300, 25));
        return row;
    }
}
