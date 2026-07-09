// --- SIMULATED OOP BACKEND DATA ---
const CAPACITY = 20;
const PRIORITY_ZONES = 5;

// Data Stores
let spots = new Array(CAPACITY).fill(null); // null = empty, Object = Ticket
let reservedSpots = {}; // spotIndex -> memberId
let activeTickets = {}; // ticketId -> Ticket Object
let memberDatabase = {}; // memberId -> UserAccount Object
let lostItems = [
    { desc: "Silver Nissan Car Keys", loc: "Sector B, EV Charging Station (Uncollected for 3 days)" },
    { desc: "Black Leather Wallet", loc: "Found near VIP Entrance (Uncollected for 5 days)" },
    { desc: "Sony Wireless Headphones", loc: "Level 1 Stairwell (Uncollected for 1 day)" }
]; // Pre-populated uncollected items
let totalRevenue = 0.0;

// Base Classes Simulation
class Vehicle {
    constructor(licensePlate, ownerName, type, baseRate) {
        this.licensePlate = licensePlate;
        this.ownerName = ownerName;
        this.type = type;
        this.baseRate = baseRate;
    }
}

class UserAccount {
    constructor(id, name, phone, license) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.license = license;
    }
}

class Ticket {
    constructor(id, vehicle, spotIndex) {
        this.id = id;
        this.vehicle = vehicle;
        this.spotIndex = spotIndex;
        this.entryTime = new Date();
    }
}

// --- UI CONTROLLERS ---

// 1. Navigation
const navBtns = document.querySelectorAll('.nav-btn');
const views = document.querySelectorAll('.view-section');

navBtns.forEach(btn => {
    btn.addEventListener('click', () => {
        navBtns.forEach(b => b.classList.remove('active'));
        views.forEach(v => v.classList.remove('active'));
        
        btn.classList.add('active');
        document.getElementById(btn.getAttribute('data-target')).classList.add('active');
    });
});

// 2. Map Generator & Renderer
const gridContainer = document.getElementById('parking-grid');

function renderGrid() {
    gridContainer.innerHTML = '';
    let availableCount = 0;

    for (let i = 0; i < CAPACITY; i++) {
        let spotDiv = document.createElement('div');
        spotDiv.classList.add('spot');
        
        let isPriority = (i < PRIORITY_ZONES);
        
        if (spots[i] !== null) {
            spotDiv.classList.add('occupied');
            spotDiv.innerText = 'Occupied';
        } else if (reservedSpots[i]) {
            spotDiv.classList.add('reserved');
            spotDiv.innerText = 'Reserved!';
        } else {
            availableCount++;
            if (isPriority) {
                spotDiv.classList.add('priority');
                spotDiv.innerText = 'VIP ' + (i + 1);
            } else {
                spotDiv.innerText = 'Spot ' + (i + 1);
            }
        }
        gridContainer.appendChild(spotDiv);
    }
    
    document.getElementById('spots-count').innerText = availableCount;
}

// 3. Event / CCTV Ticker Simulator
const eventTicker = document.getElementById('event-ticker');
const cctvTicker = document.getElementById('cctv-ticker');

const events = [
    { name: "Heavy Rain & Storm", surge: 1 },
    { name: "Local VIP Conference", surge: 2 },
    { name: "Rock Concert Nearby", surge: 1.5 },
    { name: "No Event", surge: 1 }
];
const cctvLogs = [
    "[CCTV-1] Sector A clear.",
    "[CCTV-2] Suspicious person near EV.",
    "[CCTV-3] VIP entrance gate opened.",
    "[CCTV-4] Dog roaming near exit.",
    "[CCTV-2] All systems operational."
];

let currentSurge = 1;

setInterval(() => {
    let ev = events[Math.floor(Math.random() * events.length)];
    eventTicker.innerText = `Latest Event: ${ev.name} | Surge: ${ev.surge}x`;
    eventTicker.style.color = ev.surge > 1 ? "var(--danger)" : "var(--gold)";
    currentSurge = ev.surge;
}, 15000);

setInterval(() => {
    cctvTicker.innerText = cctvLogs[Math.floor(Math.random() * cctvLogs.length)];
}, 8000);

// --- CORE PARKING LOGIC ---

function generateTicketId() {
    return 'TKT-' + Math.random().toString(36).substr(2, 6).toUpperCase();
}

function parkVehicleLogic(vehicle, isMember, memberIdStr = null, extraMsg = null) {
    let targetIndex = -1;

    // Check Reserv
    if (isMember && memberIdStr) {
        for (let key in reservedSpots) {
            if (reservedSpots[key] === memberIdStr) {
                targetIndex = parseInt(key);
                delete reservedSpots[key];
                break;
            }
        }
    }

    // Check Open Spot
    if (targetIndex === -1) {
        let startIndex = isMember ? 0 : PRIORITY_ZONES;
        for (let i = startIndex; i < CAPACITY; i++) {
            if (spots[i] === null && !reservedSpots[i]) {
                targetIndex = i;
                break;
            }
        }
    }

    if (targetIndex === -1) {
        alert(isMember ? "Lot is completely full!" : "No Regular slots! Priority zones are strictly for Members.");
        return;
    }

    // Process Park
    let tid = generateTicketId();
    let tkt = new Ticket(tid, vehicle, targetIndex);
    
    spots[targetIndex] = tkt;
    activeTickets[tid] = tkt;
    
    renderGrid();
    renderTicketsTable();
    showTicketModal(tkt, extraMsg);
}

function unparkLogic(ticketId) {
    if (!activeTickets[ticketId]) return;

    let tkt = activeTickets[ticketId];
    spots[tkt.spotIndex] = null;
    delete activeTickets[ticketId];

    // Calc dummy fee based on seconds as hours
    let now = new Date();
    let secDiff = Math.max(1, Math.floor((now - tkt.entryTime) / 1000));
    let fee = tkt.vehicle.baseRate * secDiff * currentSurge;

    totalRevenue += fee;
    document.getElementById('revenue-display').innerText = `$${totalRevenue.toFixed(2)}`;

    renderGrid();
    renderTicketsTable();
    alert(`Vehicle Checked out!\nLogin Time: ${tkt.entryTime.toLocaleTimeString()}\nLogout Time: ${now.toLocaleTimeString()}\nTotal Fee Charged: $${fee.toFixed(2)}`);
}

// --- BUTTON BINDINGS ---

// Regular Park
document.getElementById('btn-park-guest').addEventListener('click', () => {
    let lic = document.getElementById('guest-license').value;
    let own = document.getElementById('guest-owner').value;
    let typ = document.getElementById('guest-type').value;

    if (!lic || !own) return alert("Fill all fields");

    let rate = 5;
    if (typ === "Electric Vehicle") rate = 7;
    if (typ === "VIP Vehicle") rate = 15;

    let v = new Vehicle(lic, own, typ, rate);
    parkVehicleLogic(v, false, null);
});

// Member Registration
document.getElementById('btn-register').addEventListener('click', () => {
    let n = document.getElementById('reg-name').value;
    let p = document.getElementById('reg-phone').value;
    let l = document.getElementById('reg-license').value;

    if(!n || !p) return alert("Please fill Name & Phone");

    let mId = "MEM-" + Math.random().toString(36).substr(2, 5).toUpperCase();
    memberDatabase[mId] = new UserAccount(mId, n, p, l);

    alert(`Success! Your priority account was created.\nMember ID: ${mId}\n(Write this down!)`);
    
    document.getElementById('reg-name').value = '';
    document.getElementById('reg-phone').value = '';
    document.getElementById('reg-license').value = '';
});

// Smart Reserve
document.getElementById('btn-reserve').addEventListener('click', () => {
    let mId = document.getElementById('res-member-id').value;
    if (!memberDatabase[mId]) return alert("Invalid Member ID!");

    let targetSpot = -1;
    for (let i = 0; i < CAPACITY; i++) {
        if (spots[i] === null && !reservedSpots[i]) {
            targetSpot = i; break;
        }
    }

    if (targetSpot === -1) return alert("Lot is completely full!");

    reservedSpots[targetSpot] = mId;
    renderGrid();
    alert(`Reserved Spot ${targetSpot + 1} successfully! Check the map!`);
});

// Member Arrive 
document.getElementById('btn-member-park').addEventListener('click', () => {
    let mId = document.getElementById('res-member-id').value;
    let acc = memberDatabase[mId];
    if (!acc) return alert("Invalid Member ID!");

    let v = new Vehicle(acc.license, acc.name, "Member Priority Vehicle", 3.0);
    parkVehicleLogic(v, true, mId, "PRIORITY CLEARANCE GRANTED");
});

// Staff
document.getElementById('btn-staff-park').addEventListener('click', () => {
    let empId = document.getElementById('staff-id').value;
    let nm = document.getElementById('staff-name').value;
    let lic = document.getElementById('staff-license').value;

    if (!empId || !nm || !lic) return alert("Fill all fields.");

    let v = new Vehicle(lic, nm, "Staff Vehicle", 1.0);
    parkVehicleLogic(v, true, null, "STAFF LOGGED IN"); // staff bypasses priority filter
});

// Lost & Found
document.getElementById('btn-report-item').addEventListener('click', () => {
    let d = document.getElementById('lf-desc').value;
    let loc = document.getElementById('lf-loc').value;
    if (!d) return;

    lostItems.push({ desc: d, loc: loc });
    document.getElementById('lf-desc').value = '';
    document.getElementById('lf-loc').value = '';
    renderLostItems();
    alert("Item Reported!");
});

function renderLostItems() {
    let list = document.getElementById('lost-items-list');
    list.innerHTML = '';
    if (lostItems.length === 0) {
        list.innerHTML = '<li class="empty-list">No items currently reported.</li>';
        return;
    }

    lostItems.forEach((item, idx) => {
        let li = document.createElement('li');
        li.innerHTML = `<span><b>${item.desc}</b> (Found: ${item.loc})</span> <button class="claim-btn" onclick="claimItem(${idx})">Claim</button>`;
        list.appendChild(li);
    });
}

function claimItem(idx) {
    let name = prompt("SECURITY VERIFICATION: Enter your Full Name to claim this item:");
    if(!name) return;
    let phone = prompt("Enter your Phone Number:");
    if(!phone) return;
    let proof = prompt("Please provide specific details about the item (Proof of Ownership):");
    if(!proof) return;

    lostItems.splice(idx, 1);
    renderLostItems();
    alert(`Item securely claimed by ${name}!\nYour details (${phone}) and verification have been logged in the system.`);
}
window.claimItem = claimItem; // Expose to HTML

// Table
function renderTicketsTable() {
    let tbody = document.getElementById('active-tickets-body');
    tbody.innerHTML = '';

    for (let tId in activeTickets) {
        let tkt = activeTickets[tId];
        let tr = document.createElement('tr');
        
        tr.innerHTML = `
            <td>${tkt.id}</td>
            <td>${tkt.vehicle.licensePlate}</td>
            <td>${tkt.vehicle.type}</td>
            <td>Spot ${tkt.spotIndex + 1}</td>
            <td>${tkt.entryTime.toLocaleTimeString()}</td>
            <td><button class="btn btn-secondary" onclick="unparkLogic('${tkt.id}')">Checkout</button></td>
        `;
        tbody.appendChild(tr);
    }
}
window.unparkLogic = unparkLogic;

// Ticket View Modal
const modal = document.getElementById('ticket-modal');
const btnTakeTicket = document.getElementById('btn-take-ticket');

function showTicketModal(ticket, extraMsg) {
    let content = document.getElementById('receipt-content');
    
    let timeStr = ticket.entryTime.toLocaleTimeString() + " " + ticket.entryTime.toLocaleDateString();
    
    let html = `
        <div class="r-row"><span class="r-key">Ticket ID:</span> <span>${ticket.id}</span></div>
        <div class="r-row"><span class="r-key">Vehicle:</span> <span>${ticket.vehicle.type}</span></div>
        <div class="r-row"><span class="r-key">License:</span> <span>${ticket.vehicle.licensePlate}</span></div>
        <div class="r-row"><span class="r-key">Owner:</span> <span>${ticket.vehicle.ownerName}</span></div>
        <div class="r-row"><span class="r-key">Location:</span> <span>Spot ${ticket.spotIndex + 1}</span></div>
        <div class="r-row"><span class="r-key">Login Time:</span> <span>${timeStr}</span></div>
    `;

    if (extraMsg) {
        html += `<div class="ticket-msg">${extraMsg}</div>`;
    }

    content.innerHTML = html;
    modal.classList.remove('hidden');
}

btnTakeTicket.addEventListener('click', () => {
    modal.classList.add('hidden');
});

// Initialization
renderGrid();
renderLostItems(); // Initial render of uncollected items
