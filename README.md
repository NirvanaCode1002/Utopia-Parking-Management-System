# 🚗 Utopia Parking Management System

Utopia Parking Management System is a comprehensive, multi-threaded parking lot management solution. It simulates a smart parking facility with dynamic pricing, priority zones, member reservations, and real-time event-driven surge pricing. The project is implemented in both a Java Desktop Swing GUI and a premium Glassmorphism Web Interface.

---

## 🚀 Setup

### 🖥️ Desktop Swing App
1. Compile the Java files from the project root:
   ```bash
   javac -d bin src/com/utopiaparking/Main.java src/com/utopiaparking/core/*.java src/com/utopiaparking/exceptions/*.java src/com/utopiaparking/services/*.java src/com/utopiaparking/ui/*.java
   ```
2. Run the application:
   ```bash
   java -cp bin com.utopiaparking.Main
   ```

### 🌐 Web Dashboard
1. Open the [index.html](file:///c:/Users/SHREYA%20DIXIT/OneDrive/Desktop/code%20language/learning/4th%20sem/JP/assingment/assingment2/web/index.html) file directly in any modern web browser, or run a local HTTP server:
   ```bash
   python -m http.server 8000
   ```
2. Navigate to `http://localhost:8000/web` in your browser.

---

## 🔓 Access & Portals

* **Guest Access**: Walk-in parking without prior account creation. Base parking rates apply depending on vehicle type.
* **Member Portal**: Register dynamically within the app to generate a unique Member ID (e.g., `MEM-XXXXX`). Unlocks priority parking zones and reservation privileges.
* **Staff Hub**: Employee check-in portal with validation. Requires ID input (e.g., `EMP-101`), Name, and License Plate to unlock employee discount rates.

### Project Directory Structure
```text
utopia-parking-management/
├── src/
│   └── com/
│       └── utopiaparking/
│           ├── core/        # Core models (Vehicle, Ticket, VIP/Member/Staff subclassing)
│           ├── exceptions/  # Custom Exceptions (LotFull, VehicleNotFound)
│           ├── services/    # Business Logic (ParkingManager, FileService, LostAndFound)
│           ├── ui/          # Swing GUI Dashboard & custom components
│           └── Main.java    # Application entry point
├── web/
│   ├── index.html           # Web dashboard layout
│   ├── style.css            # Futuristic glassmorphism styles
│   └── app.js               # Interactive frontend controllers & OOP simulator
├── .gitignore               # Ignored binaries, temp files, and logs
└── README.md                # Project documentation
```

---

## 👥 User Roles

* **Admin/Operator**: Full control over the dashboard, live grid tracking, manual override, checkout operations, and viewing simulated events.
* **Members**: Access to Gold VIP priority zones, smart reservation holds, and discounted flat-rate pricing ($3/hr flat).
* **Staff/Employees**: Check-in privileges with flat-rate dynamic employee discounts ($1/hr flat).
* **Guests**: Standard regular parking ($5/hr), EV parking ($7/hr), and VIP parking ($15/hr).

---

## 💡 Features

* **Dual-Platform Implementation**: Includes both a full-featured Java Swing GUI Desktop Dashboard and an interactive Web Dashboard.
* **Dynamic Spot Allocation**: Automatically checks zoning restrictions and allocates regular or VIP priority slots based on user types.
* **Interactive Live Map Grid**: Real-time color-coded indicators for parking slots (Green = Available, Red = Occupied, Yellow = Reserved).
* **Smart Member Reservations**: Members can pre-book Gold VIP priority spots, which immediately update the live map.
* **Event-Driven Surge Pricing**: Real-time simulated events (e.g., Rock concerts, rainstorms, VIP conferences) trigger automatic rate surges (up to 2x).
* **Lost & Found Security Protocol**: Security check validation logging the owner's details, phone number, and proof of ownership details upon item claim.
* **Automatic Local Receipts Logging**: Automatically records receipt transactions locally to `parking_receipts.txt`.
