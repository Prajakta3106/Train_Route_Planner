const API_URL = 'http://localhost:8081/api';
let map;
let mapMarkers = [];
let mapPolylines = [];
let allStationsData = [];

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadStations();

    document.getElementById('search-form').addEventListener('submit', searchTrains);
    document.getElementById('booking-form').addEventListener('submit', confirmBooking);
    document.getElementById('cancel-form').addEventListener('submit', cancelTicket);
    document.getElementById('auth-form').addEventListener('submit', handleAuth);
    document.getElementById('toggle-auth').addEventListener('click', toggleAuthMode);
});

let isLoginMode = true;

function checkAuth() {
    const user = localStorage.getItem('trainUser');
    if (user) {
        document.getElementById('auth-section').classList.add('hidden');
        document.getElementById('auth-section').classList.remove('active');
        document.getElementById('plan-section').classList.remove('hidden');
        document.getElementById('plan-section').classList.add('active');
        document.getElementById('main-nav').style.display = 'block';
    } else {
        document.getElementById('auth-section').classList.remove('hidden');
        document.getElementById('auth-section').classList.add('active');
        document.getElementById('plan-section').classList.add('hidden');
        document.getElementById('plan-section').classList.remove('active');
        document.getElementById('main-nav').style.display = 'none';
    }
}

function toggleAuthMode(e) {
    e.preventDefault();
    isLoginMode = !isLoginMode;
    const title = document.getElementById('auth-title');
    const btn = document.getElementById('auth-submit-btn');
    const toggleLink = document.getElementById('toggle-auth');
    
    if (isLoginMode) {
        title.innerText = "Login";
        btn.innerText = "Login";
        toggleLink.innerText = "Don't have an account? Register here";
    } else {
        title.innerText = "Register";
        btn.innerText = "Register";
        toggleLink.innerText = "Already have an account? Login here";
    }
    document.getElementById('auth-message').innerText = "";
}

async function handleAuth(e) {
    e.preventDefault();
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    const msgBox = document.getElementById('auth-message');
    
    const endpoint = isLoginMode ? '/login' : '/register';
    
    try {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (!response.ok) {
            msgBox.innerText = data.message;
            msgBox.style.color = "#fca5a5";
            return;
        }
        
        if (isLoginMode) {
            localStorage.setItem('trainUser', data.username);
            checkAuth();
        } else {
            msgBox.innerText = "Registration successful! You can now login.";
            msgBox.style.color = "var(--secondary-color)";
            toggleAuthMode(new Event('click')); // Switch back to login
        }
    } catch(err) {
        msgBox.innerText = "Authentication request failed.";
        msgBox.style.color = "#fca5a5";
    }
}

function logout() {
    localStorage.removeItem('trainUser');
    checkAuth();
}

function switchTab(tab) {
    document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.glass-card').forEach(card => {
        card.classList.remove('active');
        card.classList.add('hidden');
    });

    if(tab === 'plan') {
        document.querySelector('button[onclick="switchTab(\'plan\')"]').classList.add('active');
        document.getElementById('plan-section').classList.remove('hidden');
        document.getElementById('plan-section').classList.add('active');
    } else {
        document.querySelector('button[onclick="switchTab(\'cancel\')"]').classList.add('active');
        document.getElementById('cancel-section').classList.remove('hidden');
        document.getElementById('cancel-section').classList.add('active');
    }
}

async function loadStations() {
    try {
        const response = await fetch(`${API_URL}/stations`);
        const stations = await response.json();
        allStationsData = stations;
        
        const sourceSelect = document.getElementById('source');
        const destSelect = document.getElementById('destination');
        
        stations.forEach(station => {
            sourceSelect.add(new Option(station.name, station.name));
            destSelect.add(new Option(station.name, station.name));
        });
    } catch (error) {
        console.error('Error loading stations:', error);
    }
}

async function searchTrains(e) {
    e.preventDefault();
    const source = document.getElementById('source').value;
    const dest = document.getElementById('destination').value;
    const routeType = document.getElementById('routeType').value;
    const errorMsg = document.getElementById('error-message');
    
    if (source === dest) {
        errorMsg.innerText = "Source and Destination cannot be the same.";
        return;
    }
    errorMsg.innerText = "";

    try {
        const response = await fetch(`${API_URL}/routes?source=${source}&destination=${dest}&routeType=${routeType}`);
        const data = await response.json();
        
        if (!response.ok) {
            errorMsg.innerText = data.message;
            return;
        }

        displayResults(data, source, dest);
    } catch (error) {
        errorMsg.innerText = "Failed to fetch routes. Ensure backend is running.";
    }
}

function displayResults(data, source, dest) {
    document.getElementById('plan-section').classList.add('hidden');
    document.getElementById('plan-section').classList.remove('active');
    
    const resultsSec = document.getElementById('results-section');
    resultsSec.classList.remove('hidden');
    resultsSec.classList.add('active');

    // Summary Cards
    const summaryHtml = `
        <div class="summary-box">
            <span>Total Distance</span>
            <strong>${data.totalDistance} km</strong>
        </div>
        <div class="summary-box">
            <span>Est. Time</span>
            <strong>${data.estimatedTime}</strong>
        </div>
        <div class="summary-box">
            <span>Total Fare</span>
            <strong>₹${data.totalFare}</strong>
        </div>
        <div class="summary-box">
            <span>Total Stops</span>
            <strong>${data.totalStops}</strong>
        </div>
    `;
    document.getElementById('summary-cards').innerHTML = summaryHtml;

    // Legs
    let legsHtml = '';
    data.segments.forEach((seg, index) => {
        legsHtml += `
            <div class="leg-card">
                <div class="leg-header">
                    <span>Leg ${index + 1}: ${seg.source} ➔ ${seg.destination}</span>
                    <span>Distance: ${seg.distance}km</span>
                </div>
                <div class="trains-list">
        `;
        seg.availableTrains.forEach(train => {
            legsHtml += `
                <div class="train-item">
                    <div>
                        <strong>${train.name}</strong><br>
                        <small>Seats: ${train.availableSeats} | Base Fare: ₹${train.baseFare}</small>
                    </div>
                    <button class="book-btn" onclick="initiateBooking(${train.id})">Book</button>
                </div>
            `;
        });
        legsHtml += `</div></div>`;
    });
    
    document.getElementById('legs-container').innerHTML = legsHtml;

    // Initialize/Update Google Map
    document.getElementById('map').classList.remove('hidden');
    renderMap(data.segments);
}

function initiateBooking(trainId) {
    document.getElementById('selectedTrainId').value = trainId;
    document.getElementById('results-section').classList.add('hidden');
    document.getElementById('results-section').classList.remove('active');
    
    const bookingSec = document.getElementById('booking-section');
    bookingSec.classList.remove('hidden');
    bookingSec.classList.add('active');
}

async function confirmBooking(e) {
    e.preventDefault();
    const payload = {
        passengerName: document.getElementById('passengerName').value,
        category: document.getElementById('category').value,
        trainClass: document.getElementById('trainClass').value,
        trainId: document.getElementById('selectedTrainId').value,
        journeyDate: document.getElementById('journeyDate').value
    };

    try {
        const response = await fetch(`${API_URL}/book`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        
        const ticket = await response.json();
        if(!response.ok) {
            alert(ticket.message || "Booking failed");
            return;
        }

        displayTicketCard(ticket);
    } catch(err) {
        alert("Booking request failed.");
    }
}

function displayTicketCard(ticket) {
    document.getElementById('booking-section').classList.add('hidden');
    document.getElementById('booking-section').classList.remove('active');
    
    const ticketSec = document.getElementById('ticket-section');
    ticketSec.classList.remove('hidden');
    ticketSec.classList.add('active');

    const ticketHtml = `
        <div class="ticket-header">
            <h3>Confirmed Ticket</h3>
            <div class="pnr">${ticket.pnr}</div>
            <small>Status: ${ticket.status}</small>
        </div>
        <div class="ticket-details">
            <div class="detail-group">
                <label>Passenger</label>
                <span>${ticket.passengerName} (${ticket.category})</span>
            </div>
            <div class="detail-group">
                <label>Train</label>
                <span>${ticket.trainName} [${ticket.trainClass}]</span>
            </div>
            <div class="detail-group">
                <label>Route</label>
                <span>${ticket.source} ➔ ${ticket.destination}</span>
            </div>
            <div class="detail-group">
                <label>Journey Date</label>
                <span>${ticket.journeyDate}</span>
            </div>
            <div class="detail-group">
                <label>Final Fare</label>
                <span>₹${ticket.finalFare}</span>
            </div>
        </div>
    `;
    document.getElementById('ticket-card').innerHTML = ticketHtml;
}

async function cancelTicket(e) {
    e.preventDefault();
    const pnr = document.getElementById('pnrInput').value;
    const msgBox = document.getElementById('cancel-message');

    try {
        const response = await fetch(`${API_URL}/cancel`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ pnr })
        });
        
        const data = await response.json();
        if(!response.ok) {
            msgBox.innerText = data.message || "Cancellation failed";
            msgBox.style.color = "#fca5a5";
            return;
        }

        msgBox.innerText = `Ticket ${data.pnr} successfully CANCELLED.`;
        msgBox.style.color = "var(--secondary-color)";
    } catch(err) {
        msgBox.innerText = "Cancellation request failed.";
    }
}

function resetApp() {
    window.location.reload();
}

// Map logic
function initMap() {
    // Basic map initialization callback
    map = new google.maps.Map(document.getElementById("map"), {
        center: { lat: 19.7515, lng: 75.7139 }, // Center of Maharashtra
        zoom: 6
    });
}

function renderMap(segments) {
    if (!map) return;
    
    // Clear previous
    mapMarkers.forEach(m => m.setMap(null));
    mapPolylines.forEach(p => p.setMap(null));
    mapMarkers = [];
    mapPolylines = [];

    // Mock coordinates for demo
    const mockCoords = {
        "Pune": { lat: 18.5204, lng: 73.8567 },
        "Daund": { lat: 18.4608, lng: 74.5828 },
        "Ahilyanagar": { lat: 19.0948, lng: 74.7480 }, // Ahmednagar
        "Kopargaon": { lat: 19.8890, lng: 74.4754 },
        "Manmad": { lat: 20.2520, lng: 74.4379 },
        "Bhusawal": { lat: 21.0455, lng: 75.7628 },
        "Akola": { lat: 20.7059, lng: 77.0019 },
        "Badnera": { lat: 20.8653, lng: 77.7562 },
        "Wardha": { lat: 20.7453, lng: 78.6022 },
        "Nagpur": { lat: 21.1458, lng: 79.0882 },
        "Nashik": { lat: 19.9975, lng: 73.7898 },
        "Mumbai": { lat: 19.0760, lng: 72.8777 },
        "Kolhapur": { lat: 16.7050, lng: 74.2433 }
    };

    let pathCoords = [];
    const bounds = new google.maps.LatLngBounds();

    // Extract ordered stations
    let stationList = [];
    if(segments.length > 0) {
        stationList.push(segments[0].source);
        segments.forEach(s => stationList.push(s.destination));
    }

    // Add standard markers for ALL predefined stations
    for (const [stName, pos] of Object.entries(mockCoords)) {
        const marker = new google.maps.Marker({
            position: pos,
            map: map,
            title: stName
        });
        mapMarkers.push(marker);
    }

    // Build the route path
    stationList.forEach(st => {
        if(mockCoords[st]) {
            const pos = mockCoords[st];
            pathCoords.push(pos);
            bounds.extend(pos);
        }
    });

    if(pathCoords.length > 1) {
        const routePath = new google.maps.Polyline({
            path: pathCoords,
            geodesic: true,
            strokeColor: "#10b981",
            strokeOpacity: 1.0,
            strokeWeight: 4,
            map: map
        });
        mapPolylines.push(routePath);
        map.fitBounds(bounds);
    }
}
