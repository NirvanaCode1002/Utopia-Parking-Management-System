package com.utopiaparking.ui;

import com.utopiaparking.core.*;
import com.utopiaparking.exceptions.InvalidTicketException;
import com.utopiaparking.exceptions.LotFullException;
import com.utopiaparking.services.AccountManager;
import com.utopiaparking.services.EventSimulator;
import com.utopiaparking.services.LostAndFound;
import com.utopiaparking.services.ParkingManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainDashboard extends JFrame implements EventSimulator.EventTriggerListener {

    private ParkingManager parkingManager;
    private LostAndFound lostAndFound;
    private EventSimulator eventSimulator;
    private AccountManager accountManager;

    // UI Structure
    private JPanel cardsPanel;
    private CardLayout cardLayout;

    // Header & Tickers
    private JLabel lblEventTicker;
    private JLabel lblCctvFeed;
    private JLabel lblRevenue;

    // Dashboard Items
    private ParkingGridPanel parkingGridPanel;
    private JLabel lblAvailableSpots;
    
    // Parking UI
    private JTextField txtLicensePlate;
    private JTextField txtOwnerName;
    private JComboBox<String> cbVehicleType;
    private DefaultTableModel activeTicketsModel;

    // Staff/Employee UI
    private JTextField txtStaffLicense;
    private JTextField txtStaffName;
    private JTextField txtStaffEmpId;

    // Registration UI
    private JTextField txtRegName;
    private JTextField txtRegPhone;
    private JTextField txtRegLicense;
    
    // Reservation UI
    private JTextField txtResMemberId;

    // Lost & Found UI
    private JTextField txtItemDesc;
    private JTextField txtLocationFound;
    private DefaultTableModel lostItemModel;

    // Theme Colors
    private final Color bgColor = new Color(30, 30, 30);
    private final Color panelColor = new Color(45, 45, 45);
    private final Color accentColor = new Color(74, 183, 255);
    private final Color sidebarColor = new Color(20, 20, 20);
    private final Color priorityColor = new Color(241, 196, 15);
    private final Color textColor = new Color(230, 230, 230);
    private final Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 18);

    public MainDashboard() {
        parkingManager = new ParkingManager(20);
        lostAndFound = new LostAndFound();
        accountManager = new AccountManager();
        eventSimulator = new EventSimulator(this);
        parkingManager.setEventSimulator(eventSimulator);
        
        // Pre-populate some uncollected lost items
        lostAndFound.registerItem("Silver Nissan Car Keys", "Sector B, EV Charging Station (Uncollected for 3 days)");
        lostAndFound.registerItem("Black Leather Wallet", "Found near VIP Entrance (Uncollected for 5 days)");
        lostAndFound.registerItem("Sony Wireless Headphones", "Level 1 Stairwell (Uncollected for 1 day)");

        setTitle("Grand Utopia Parking HUB v3 - Premium");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        eventSimulator.start();
    }

    private void initUI() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(bgColor);
        setContentPane(contentPane);

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(new Color(15, 15, 15));
        
        lblEventTicker = new JLabel("Latest Event: No Event | Surge: 1x");
        lblEventTicker.setForeground(new Color(255, 215, 0));
        lblEventTicker.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblEventTicker.setHorizontalAlignment(SwingConstants.CENTER);
        
        lblCctvFeed = new JLabel("[CCTV System initializing...]");
        lblCctvFeed.setForeground(new Color(170, 170, 170));
        lblCctvFeed.setFont(new Font("Consolas", Font.PLAIN, 12));
        lblCctvFeed.setHorizontalAlignment(SwingConstants.CENTER);
        
        headerPanel.add(lblEventTicker);
        headerPanel.add(lblCctvFeed);
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        contentPane.add(headerPanel, BorderLayout.NORTH);

        // Sidebar Navigation
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(sidebarColor);
        sidebarPanel.setPreferredSize(new Dimension(200, 0));
        sidebarPanel.setBorder(new EmptyBorder(20, 10, 20, 10));

        lblRevenue = new JLabel("Revenue: $0.00");
        lblRevenue.setForeground(new Color(46, 204, 113));
        lblRevenue.setFont(titleFont);
        lblRevenue.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarPanel.add(lblRevenue);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton btnPark = createNavButton("1. Parking HQ");
        JButton btnStaff = createNavButton("2. Employee Hub");
        JButton btnRegister = createNavButton("3. Member Portal");
        JButton btnLost = createNavButton("4. Lost & Found");
        
        sidebarPanel.add(btnPark);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebarPanel.add(btnRegister);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebarPanel.add(btnStaff);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebarPanel.add(btnLost);
        contentPane.add(sidebarPanel, BorderLayout.WEST);

        // Card Layout for main content
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setBackground(bgColor);

        cardsPanel.add(createParkingHqPanel(), "ParkHub");
        cardsPanel.add(createMemberPortalPanel(), "Registration");
        cardsPanel.add(createEmployeePanel(), "Employee");
        cardsPanel.add(createLostPanel(), "LostFound");

        contentPane.add(cardsPanel, BorderLayout.CENTER);

        // Nav Actions
        btnPark.addActionListener(e -> cardLayout.show(cardsPanel, "ParkHub"));
        btnRegister.addActionListener(e -> cardLayout.show(cardsPanel, "Registration"));
        btnStaff.addActionListener(e -> cardLayout.show(cardsPanel, "Employee"));
        btnLost.addActionListener(e -> cardLayout.show(cardsPanel, "LostFound"));
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setBackground(panelColor);
        btn.setForeground(accentColor);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(accentColor, 1));
        return btn;
    }

    private JPanel createParkingHqPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topSplit = new JPanel(new GridLayout(1, 2, 10, 10));
        topSplit.setBackground(bgColor);

        // Customer Input Form
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBackground(panelColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(accentColor), "Walk-in & Guest Parking", 0, 0, mainFont, accentColor));

        formPanel.add(createLabel("License Plate:"));
        txtLicensePlate = new JTextField();
        formPanel.add(txtLicensePlate);

        formPanel.add(createLabel("Owner Name:"));
        txtOwnerName = new JTextField();
        formPanel.add(txtOwnerName);

        formPanel.add(createLabel("Vehicle Type:"));
        cbVehicleType = new JComboBox<>(new String[]{"Regular Car", "Electric Vehicle", "VIP Vehicle"});
        formPanel.add(cbVehicleType);

        JButton btnPark = new JButton("Print Ticket & Park");
        styleButton(btnPark);
        formPanel.add(btnPark);

        lblAvailableSpots = createLabel("Lots Total: " + parkingManager.getCapacity());
        lblAvailableSpots.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(lblAvailableSpots);
        
        topSplit.add(formPanel);

        // The Visual Map
        parkingGridPanel = new ParkingGridPanel(parkingManager);
        parkingGridPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(priorityColor), "Live Dynamic Zoning Map", 0, 0, mainFont, priorityColor));
        topSplit.add(parkingGridPanel);

        panel.add(topSplit, BorderLayout.NORTH);

        // Bottom section for Active Cars Table
        activeTicketsModel = new DefaultTableModel(new String[]{"Ticket ID", "License Plate", "Type", "Spot Loc", "Login Time"}, 0);
        JTable table = new JTable(activeTicketsModel);
        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(bgColor);

        JButton btnUnpark = new JButton("Unpark Selected (Checkout)");
        styleButton(btnUnpark);
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(btnUnpark, BorderLayout.EAST);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnPark.addActionListener(e -> handleParkCustomer());
        btnUnpark.addActionListener(e -> handleUnpark(table));

        return panel;
    }

    private JPanel createMemberPortalPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Let's create Account Registration Form
        JPanel regPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        regPanel.setBackground(panelColor);
        regPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(priorityColor), "1. Register Membership Account", 0, 0, titleFont, priorityColor));
        
        regPanel.add(createLabel("Full Name:"));
        txtRegName = new JTextField();
        regPanel.add(txtRegName);

        regPanel.add(createLabel("Phone Number:"));
        txtRegPhone = new JTextField();
        regPanel.add(txtRegPhone);

        regPanel.add(createLabel("License Plate Defaults:"));
        txtRegLicense = new JTextField();
        regPanel.add(txtRegLicense);

        JButton btnRegister = new JButton("Create Member Account");
        btnRegister.setBackground(priorityColor);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setFocusPainted(false);
        regPanel.add(btnRegister);

        // Smart Booking Panel
        JPanel resPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        resPanel.setBackground(panelColor);
        resPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(accentColor), "2. Smart Priority Booking", 0, 0, titleFont, accentColor));
        
        resPanel.add(createLabel("Already a Member? Enter your Member ID to Smart Book and skip the line!"));
        txtResMemberId = new JTextField();
        resPanel.add(txtResMemberId);

        JButton btnReserve = new JButton("Reserve Spot (Turns map Yellow)");
        btnReserve.setBackground(new Color(243, 156, 18));
        btnReserve.setForeground(Color.BLACK);
        btnReserve.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resPanel.add(btnReserve);

        JButton btnEnterLot = new JButton("Arrived: Enter Priority Zone with Member ID");
        btnEnterLot.setBackground(priorityColor);
        btnEnterLot.setFocusPainted(false);
        resPanel.add(btnEnterLot);

        panel.add(regPanel);
        panel.add(resPanel);

        // Actions
        btnRegister.addActionListener(e -> {
            String name = txtRegName.getText();
            String phone = txtRegPhone.getText();
            String lic = txtRegLicense.getText();
            if(!name.isEmpty() && !phone.isEmpty()) {
                String mId = accountManager.registerMember(name, phone, lic);
                JOptionPane.showMessageDialog(this, "Success! Your Member ID is: " + mId + "\nKeep this safe.");
                txtRegName.setText("");
                txtRegPhone.setText("");
                txtRegLicense.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Please fill required fields.");
            }
        });

        btnReserve.addActionListener(e -> {
            String mId = txtResMemberId.getText();
            if (accountManager.isMember(mId)) {
                try {
                    int spot = parkingManager.reserveSmartSpot(mId);
                    updateMetrics();
                    JOptionPane.showMessageDialog(this, "Reserved successfully! Spot " + (spot+1) + " is being held for you.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Member ID.");
            }
        });

        btnEnterLot.addActionListener(e -> {
            String mId = txtResMemberId.getText();
            UserAccount acc = accountManager.getMember(mId);
            if (acc != null) {
                Vehicle v = new MemberVehicle(acc.getDefaultLicensePlate(), acc.getFullName(), mId);
                processPark(v, "MEMBER PRIORITY ACCESS GRANTED");
                txtResMemberId.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Member ID.");
            }
        });

        return panel;
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBackground(panelColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(255, 175, 75)), "Staff/Employee Check-in", 0, 0, mainFont, new Color(255, 175, 75)));

        formPanel.add(createLabel("Employee Badge ID:"));
        txtStaffEmpId = new JTextField();
        formPanel.add(txtStaffEmpId);

        formPanel.add(createLabel("Staff Member Name:"));
        txtStaffName = new JTextField();
        formPanel.add(txtStaffName);

        formPanel.add(createLabel("Vehicle License Plate:"));
        txtStaffLicense = new JTextField();
        formPanel.add(txtStaffLicense);

        JButton btnStaffPark = new JButton("Register Employee Vehicle");
        btnStaffPark.setBackground(new Color(255, 175, 75));
        btnStaffPark.setForeground(Color.BLACK);
        btnStaffPark.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnStaffPark.setFocusPainted(false);
        formPanel.add(btnStaffPark);
        
        JLabel staffDesc = new JLabel("<html>Staff receive a highly discounted flat rate using Dynamic Dispatch mapping to 'StaffVehicle'. It maps dynamically to the same lot map!</html>");
        staffDesc.setForeground(new Color(200, 200, 200));
        formPanel.add(staffDesc);

        panel.add(formPanel, BorderLayout.NORTH);

        btnStaffPark.addActionListener(e -> {
            String license = txtStaffLicense.getText();
            String owner = txtStaffName.getText();
            String empId = txtStaffEmpId.getText();

            if (!license.isEmpty() && !owner.isEmpty()) {
                Vehicle v = new StaffVehicle(license, owner, empId);
                processPark(v, "STAFF LOGGED IN");
                txtStaffLicense.setText("");
                txtStaffName.setText("");
                txtStaffEmpId.setText("");
            }
        });

        return panel;
    }

    private JPanel createLostPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(bgColor);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBackground(panelColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(accentColor), "Report Found Item", 0, 0, mainFont, accentColor));

        formPanel.add(createLabel("Item Description:"));
        txtItemDesc = new JTextField();
        formPanel.add(txtItemDesc);

        formPanel.add(createLabel("Location Found:"));
        txtLocationFound = new JTextField();
        formPanel.add(txtLocationFound);

        JButton btnReport = new JButton("Report Item");
        styleButton(btnReport);
        formPanel.add(btnReport);

        lostItemModel = new DefaultTableModel(new String[]{"Description", "Found At", "Status"}, 0);
        JTable table = new JTable(lostItemModel);
        table.setBackground(panelColor);
        table.setForeground(textColor);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(bgColor);

        JButton btnClaim = new JButton("Claim Selected Item");
        styleButton(btnClaim);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(btnClaim, BorderLayout.EAST);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        btnReport.addActionListener(e -> {
            lostAndFound.registerItem(txtItemDesc.getText(), txtLocationFound.getText());
            txtItemDesc.setText("");
            txtLocationFound.setText("");
            refreshLostItems();
            JOptionPane.showMessageDialog(this, "Item reported!");
        });

        btnClaim.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                JPanel claimPanel = new JPanel(new GridLayout(0, 1));
                claimPanel.add(new JLabel("Claimant Full Name:"));
                JTextField nameInput = new JTextField();
                claimPanel.add(nameInput);
                
                claimPanel.add(new JLabel("Phone Number:"));
                JTextField phoneInput = new JTextField();
                claimPanel.add(phoneInput);
                
                claimPanel.add(new JLabel("Proof of Ownership (Describe item features):"));
                JTextField proofInput = new JTextField();
                claimPanel.add(proofInput);

                int result = JOptionPane.showConfirmDialog(this, claimPanel, 
                        "Security Verification: Claim Item", JOptionPane.OK_CANCEL_OPTION);

                if (result == JOptionPane.OK_OPTION) {
                    if (nameInput.getText().trim().isEmpty() || phoneInput.getText().trim().isEmpty() || proofInput.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "You must provide ALL information to claim an item for security purposes!", "Missing Information", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    String desc = (String) lostItemModel.getValueAt(row, 0);
                    boolean success = lostAndFound.claimItem(desc);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Item legally claimed by " + nameInput.getText() + ".\nContact details (" + phoneInput.getText() + ") have been securely logged.");
                        refreshLostItems();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item from the list to claim.");
            }
        });
        
        refreshLostItems(); // Initial render of uncollected items

        return panel;
    }

    private void handleParkCustomer() {
        String license = txtLicensePlate.getText();
        String owner = txtOwnerName.getText();
        String type = (String) cbVehicleType.getSelectedItem();

        if (license.isEmpty() || owner.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all customer fields.");
            return;
        }

        Vehicle v;
        if ("Electric Vehicle".equals(type)) {
            v = new ElectricVehicle(license, owner, 100);
        } else if ("VIP Vehicle".equals(type)) {
            v = new VipVehicle(license, owner);
        } else {
            v = new RegularCar(license, owner);
        }
        
        processPark(v, null);
        txtLicensePlate.setText("");
        txtOwnerName.setText("");
    }

    private void processPark(Vehicle v, String extraMsg) {
        try {
            Ticket ticket = parkingManager.parkVehicle(v);
            java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
            activeTicketsModel.addRow(new Object[]{ticket.getTicketId(), v.getLicensePlate(), v.getVehicleType(), v.getParkLocation(), ticket.getEntryTime().format(dtf)});
            
            updateMetrics();

            // POPUP The Visual Digital Ticket
            DigitalTicketView ticketView = new DigitalTicketView(this, ticket, extraMsg);
            ticketView.setVisible(true);

        } catch (LotFullException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error or Blocked", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUnpark(JTable table) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String ticketId = (String) activeTicketsModel.getValueAt(row, 0);
            try {
                ParkingManager.CheckoutResult result = parkingManager.removeVehicle(ticketId);
                activeTicketsModel.removeRow(row);
                updateMetrics();
                java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
                JOptionPane.showMessageDialog(this, "Vehicle Checked out.\nLogin Time: " + result.loginTime.format(dtf) + "\nLogout Time: " + result.logoutTime.format(dtf) + "\nTotal Fee: $" + String.format("%.2f", result.fee) + "\nReceipt saved to file.");
            } catch (InvalidTicketException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshLostItems() {
        lostItemModel.setRowCount(0);
        List<LostAndFound.LostItem> items = lostAndFound.getUnclaimedItems();
        for (LostAndFound.LostItem item : items) {
            lostItemModel.addRow(new Object[]{item.description, item.locationFound, "Unclaimed"});
        }
    }

    private void updateMetrics() {
        parkingGridPanel.refreshGrid();
        lblRevenue.setText("Revenue: $" + String.format("%.2f", parkingManager.getTotalRevenue()));
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(textColor);
        lbl.setFont(mainFont);
        return lbl;
    }

    private void styleButton(JButton btn) {
        btn.setBackground(accentColor);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
    }

    @Override
    public void onEventTriggered(String eventName, int multiplier) {
        SwingUtilities.invokeLater(() -> {
            lblEventTicker.setText("Latest Event: " + eventName + " | Surge: " + multiplier + "x");
            if (multiplier > 1) {
                lblEventTicker.setForeground(new Color(255, 99, 71));
            } else {
                lblEventTicker.setForeground(new Color(255, 215, 0));
            }
        });
    }

    @Override
    public void onCctvUpdate(String message) {
        SwingUtilities.invokeLater(() -> {
            lblCctvFeed.setText(message);
        });
    }
}
