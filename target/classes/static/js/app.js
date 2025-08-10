// Event Booking System Frontend JavaScript
// API Base URL
const API_BASE_URL = '/api/v1';

// Global variables
let currentUser = null;
let currentEvent = null;
let currentPage = 0;
let totalPages = 0;

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    loadEvents();
    loadVenues();
    loadStats();
    setupEventListeners();
});

// Setup event listeners
function setupEventListeners() {
    // Login form submission
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    
    // Register form submission
    document.getElementById('registerForm').addEventListener('submit', handleRegister);
    
    // Booking form submission
    document.getElementById('bookingForm').addEventListener('submit', handleBooking);
    
    // Booking seats input change
    document.getElementById('bookingSeats').addEventListener('input', updateBookingTotal);
    
    // Search input enter key
    document.getElementById('searchInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            searchEvents();
        }
    });
}

// API Helper Functions
async function apiCall(endpoint, options = {}) {
    try {
        const url = `${API_BASE_URL}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        };

        // Add authorization header if user is logged in
        if (currentUser && currentUser.token) {
            config.headers['Authorization'] = `Bearer ${currentUser.token}`;
        }

        const response = await axios(config);
        return response.data;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// Load Events
async function loadEvents(page = 0, filters = {}) {
    try {
        showLoading(true);
        hideError();

        let url = `/events?page=${page}&size=8`;
        
        // Add filters
        if (filters.search) url += `&search=${encodeURIComponent(filters.search)}`;
        if (filters.category) url += `&category=${encodeURIComponent(filters.category)}`;
        if (filters.priceRange) url += `&priceRange=${encodeURIComponent(filters.priceRange)}`;
        if (filters.dateFilter) url += `&dateFilter=${encodeURIComponent(filters.dateFilter)}`;

        const data = await apiCall(url);
        displayEvents(data.content);
        setupPagination(data.totalPages, data.number);
        currentPage = data.number;
        totalPages = data.totalPages;
    } catch (error) {
        showError('Failed to load events. Please try again.');
    } finally {
        showLoading(false);
    }
}

// Display Events
function displayEvents(events) {
    const eventsGrid = document.getElementById('eventsGrid');
    eventsGrid.innerHTML = '';

    if (events.length === 0) {
        eventsGrid.innerHTML = `
            <div class="col-12 text-center">
                <div class="alert alert-info">
                    <i class="fas fa-info-circle me-2"></i>
                    No events found matching your criteria.
                </div>
            </div>
        `;
        return;
    }

    events.forEach(event => {
        const eventCard = createEventCard(event);
        eventsGrid.appendChild(eventCard);
    });
}

// Create Event Card
function createEventCard(event) {
    const col = document.createElement('div');
    col.className = 'col-lg-3 col-md-6 mb-4';
    
    const statusBadge = getStatusBadge(event.status);
    const eventDate = new Date(event.eventDate).toLocaleDateString();
    const eventTime = new Date(event.eventDate).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});
    
    col.innerHTML = `
        <div class="card event-card h-100">
            ${statusBadge}
            <img src="${event.imageUrl || 'https://via.placeholder.com/300x200?text=Event'}" 
                 class="card-img-top event-image" alt="${event.title}">
            <div class="card-body d-flex flex-column">
                <h5 class="card-title">${event.title}</h5>
                <p class="card-text text-muted">
                    <i class="fas fa-calendar me-1"></i>${eventDate} at ${eventTime}
                </p>
                <p class="card-text text-muted">
                    <i class="fas fa-map-marker-alt me-1"></i>${event.venue?.name || 'Venue TBD'}
                </p>
                <p class="card-text">${event.description?.substring(0, 100)}${event.description?.length > 100 ? '...' : ''}</p>
                <div class="mt-auto">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span class="badge bg-primary">${event.category}</span>
                        <span class="text-success fw-bold">$${event.price}</span>
                    </div>
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <small class="text-muted">
                            <i class="fas fa-users me-1"></i>${event.availableSeats} seats left
                        </small>
                        <small class="text-muted">
                            <i class="fas fa-clock me-1"></i>${event.durationMinutes} min
                        </small>
                    </div>
                    <button class="btn btn-primary w-100" onclick="bookEvent(${event.id})" 
                            ${event.availableSeats <= 0 ? 'disabled' : ''}>
                        ${event.availableSeats <= 0 ? 'Sold Out' : 'Book Now'}
                    </button>
                </div>
            </div>
        </div>
    `;
    
    return col;
}

// Get Status Badge
function getStatusBadge(status) {
    const statusMap = {
        'UPCOMING': 'success',
        'SOLD_OUT': 'danger',
        'CANCELLED': 'secondary',
        'COMPLETED': 'info',
        'DRAFT': 'warning'
    };
    
    const color = statusMap[status] || 'secondary';
    return `<span class="badge bg-${color} status-badge">${status.replace('_', ' ')}</span>`;
}

// Load Venues
async function loadVenues() {
    try {
        const venues = await apiCall('/venues');
        displayVenues(venues);
    } catch (error) {
        console.error('Failed to load venues:', error);
    }
}

// Display Venues
function displayVenues(venues) {
    const venuesGrid = document.getElementById('venuesGrid');
    venuesGrid.innerHTML = '';

    venues.slice(0, 4).forEach(venue => {
        const col = document.createElement('div');
        col.className = 'col-lg-3 col-md-6 mb-4';
        
        col.innerHTML = `
            <div class="card h-100">
                <img src="${venue.imageUrl || 'https://via.placeholder.com/300x200?text=Venue'}" 
                     class="card-img-top" style="height: 200px; object-fit: cover;" alt="${venue.name}">
                <div class="card-body">
                    <h5 class="card-title">${venue.name}</h5>
                    <p class="card-text text-muted">
                        <i class="fas fa-map-marker-alt me-1"></i>${venue.city}, ${venue.state || ''}
                    </p>
                    <p class="card-text">${venue.description?.substring(0, 100)}${venue.description?.length > 100 ? '...' : ''}</p>
                    <div class="d-flex justify-content-between align-items-center">
                        <span class="badge bg-info">
                            <i class="fas fa-users me-1"></i>${venue.capacity} capacity
                        </span>
                        <span class="badge bg-${venue.active ? 'success' : 'secondary'}">
                            ${venue.active ? 'Active' : 'Inactive'}
                        </span>
                    </div>
                </div>
            </div>
        `;
        
        venuesGrid.appendChild(col);
    });
}

// Load Stats
async function loadStats() {
    try {
        // In a real application, you would have dedicated endpoints for stats
        // For now, we'll simulate the stats
        document.getElementById('totalEvents').textContent = '8';
        document.getElementById('totalVenues').textContent = '5';
        document.getElementById('totalBookings').textContent = '6';
    } catch (error) {
        console.error('Failed to load stats:', error);
    }
}

// Search Events
function searchEvents() {
    const searchTerm = document.getElementById('searchInput').value.trim();
    const filters = { search: searchTerm };
    loadEvents(0, filters);
}

// Filter Events
function filterEvents() {
    const category = document.getElementById('categoryFilter').value;
    const priceRange = document.getElementById('priceFilter').value;
    const dateFilter = document.getElementById('dateFilter').value;
    
    const filters = {};
    if (category) filters.category = category;
    if (priceRange) filters.priceRange = priceRange;
    if (dateFilter) filters.dateFilter = dateFilter;
    
    loadEvents(0, filters);
}

// Clear Filters
function clearFilters() {
    document.getElementById('categoryFilter').value = '';
    document.getElementById('priceFilter').value = '';
    document.getElementById('dateFilter').value = '';
    document.getElementById('searchInput').value = '';
    loadEvents(0, {});
}

// Setup Pagination
function setupPagination(totalPages, currentPage) {
    const pagination = document.getElementById('pagination');
    pagination.innerHTML = '';

    if (totalPages <= 1) return;

    // Previous button
    const prevLi = document.createElement('li');
    prevLi.className = `page-item ${currentPage === 0 ? 'disabled' : ''}`;
    prevLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${currentPage - 1})">Previous</a>`;
    pagination.appendChild(prevLi);

    // Page numbers
    for (let i = 0; i < totalPages; i++) {
        const li = document.createElement('li');
        li.className = `page-item ${i === currentPage ? 'active' : ''}`;
        li.innerHTML = `<a class="page-link" href="#" onclick="changePage(${i})">${i + 1}</a>`;
        pagination.appendChild(li);
    }

    // Next button
    const nextLi = document.createElement('li');
    nextLi.className = `page-item ${currentPage === totalPages - 1 ? 'disabled' : ''}`;
    nextLi.innerHTML = `<a class="page-link" href="#" onclick="changePage(${currentPage + 1})">Next</a>`;
    pagination.appendChild(nextLi);
}

// Change Page
function changePage(page) {
    if (page < 0 || page >= totalPages) return;
    loadEvents(page);
}

// Show/Hide Loading
function showLoading(show) {
    const spinner = document.getElementById('loadingSpinner');
    const eventsGrid = document.getElementById('eventsGrid');
    
    if (show) {
        spinner.style.display = 'block';
        eventsGrid.style.display = 'none';
    } else {
        spinner.style.display = 'none';
        eventsGrid.style.display = 'flex';
    }
}

// Show/Hide Error
function showError(message) {
    const errorDiv = document.getElementById('errorMessage');
    const errorText = document.getElementById('errorText');
    errorText.textContent = message;
    errorDiv.style.display = 'block';
}

function hideError() {
    document.getElementById('errorMessage').style.display = 'none';
}

// Modal Functions
function showLoginModal() {
    const modal = new bootstrap.Modal(document.getElementById('loginModal'));
    modal.show();
}

function showRegisterModal() {
    const modal = new bootstrap.Modal(document.getElementById('registerModal'));
    modal.show();
}

// Handle Login
async function handleLogin(event) {
    event.preventDefault();
    
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    
    try {
        const response = await apiCall('/auth/login', {
            method: 'POST',
            data: { username, password }
        });
        
        currentUser = {
            username: response.username,
            token: response.token,
            role: response.role
        };
        
        // Store user data in localStorage
        localStorage.setItem('currentUser', JSON.stringify(currentUser));
        
        // Close modal and update UI
        bootstrap.Modal.getInstance(document.getElementById('loginModal')).hide();
        updateUIAfterLogin();
        
        // Show success message
        showAlert('Login successful!', 'success');
        
    } catch (error) {
        showAlert('Login failed. Please check your credentials.', 'danger');
    }
}

// Handle Register
async function handleRegister(event) {
    event.preventDefault();
    
    const formData = {
        username: document.getElementById('registerUsername').value,
        email: document.getElementById('registerEmail').value,
        firstName: document.getElementById('registerFirstName').value,
        lastName: document.getElementById('registerLastName').value,
        password: document.getElementById('registerPassword').value
    };
    
    try {
        await apiCall('/auth/register', {
            method: 'POST',
            data: formData
        });
        
        // Close modal and show success message
        bootstrap.Modal.getInstance(document.getElementById('registerModal')).hide();
        showAlert('Registration successful! Please login.', 'success');
        
        // Clear form
        event.target.reset();
        
    } catch (error) {
        showAlert('Registration failed. Please try again.', 'danger');
    }
}

// Update UI After Login
function updateUIAfterLogin() {
    const loginBtn = document.querySelector('button[onclick="showLoginModal()"]');
    const registerBtn = document.querySelector('button[onclick="showRegisterModal()"]');
    
    loginBtn.innerHTML = `<i class="fas fa-user me-1"></i>${currentUser.username}`;
    loginBtn.onclick = showUserMenu;
    loginBtn.className = 'btn btn-outline-light me-2';
    
    registerBtn.innerHTML = `<i class="fas fa-sign-out-alt me-1"></i>Logout`;
    registerBtn.onclick = logout;
    registerBtn.className = 'btn btn-danger';
}

// Show User Menu
function showUserMenu() {
    // In a real application, you would show a dropdown menu
    // For now, we'll just show an alert
    alert(`Welcome, ${currentUser.username}! (Role: ${currentUser.role})`);
}

// Logout
function logout() {
    currentUser = null;
    localStorage.removeItem('currentUser');
    
    const loginBtn = document.querySelector('button[onclick="showUserMenu()"]');
    const logoutBtn = document.querySelector('button[onclick="logout()"]');
    
    loginBtn.innerHTML = `<i class="fas fa-sign-in-alt me-1"></i>Login`;
    loginBtn.onclick = showLoginModal;
    loginBtn.className = 'btn btn-outline-light me-2';
    
    logoutBtn.innerHTML = `<i class="fas fa-user-plus me-1"></i>Register`;
    logoutBtn.onclick = showRegisterModal;
    logoutBtn.className = 'btn btn-primary';
    
    showAlert('Logged out successfully!', 'info');
}

// Book Event
async function bookEvent(eventId) {
    if (!currentUser) {
        showAlert('Please login to book events.', 'warning');
        showLoginModal();
        return;
    }
    
    try {
        const event = await apiCall(`/events/${eventId}`);
        currentEvent = event;
        
        // Populate booking modal
        document.getElementById('eventDetails').innerHTML = `
            <div class="alert alert-info">
                <h6>${event.title}</h6>
                <p class="mb-1"><strong>Date:</strong> ${new Date(event.eventDate).toLocaleDateString()}</p>
                <p class="mb-1"><strong>Time:</strong> ${new Date(event.eventDate).toLocaleTimeString()}</p>
                <p class="mb-1"><strong>Price per seat:</strong> $${event.price}</p>
                <p class="mb-3"><strong>Available seats:</strong> ${event.availableSeats}</p>
            </div>
        `;
        
        // Reset booking form
        document.getElementById('bookingSeats').value = '1';
        updateBookingTotal();
        
        // Show modal
        const modal = new bootstrap.Modal(document.getElementById('bookingModal'));
        modal.show();
        
    } catch (error) {
        showAlert('Failed to load event details.', 'danger');
    }
}

// Update Booking Total
function updateBookingTotal() {
    const seats = parseInt(document.getElementById('bookingSeats').value) || 0;
    const price = currentEvent ? currentEvent.price : 0;
    const total = seats * price;
    document.getElementById('bookingTotal').value = `$${total.toFixed(2)}`;
}

// Handle Booking
async function handleBooking(event) {
    event.preventDefault();
    
    const numberOfSeats = parseInt(document.getElementById('bookingSeats').value);
    const totalAmount = numberOfSeats * currentEvent.price;
    
    try {
        await apiCall('/bookings', {
            method: 'POST',
            data: {
                eventId: currentEvent.id,
                numberOfSeats: numberOfSeats,
                totalAmount: totalAmount
            }
        });
        
        // Close modal and show success message
        bootstrap.Modal.getInstance(document.getElementById('bookingModal')).hide();
        showAlert('Booking successful!', 'success');
        
        // Reload events to update availability
        loadEvents(currentPage);
        
    } catch (error) {
        showAlert('Booking failed. Please try again.', 'danger');
    }
}

// Show Alert
function showAlert(message, type) {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
    alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    
    document.body.appendChild(alertDiv);
    
    // Auto-remove after 5 seconds
    setTimeout(() => {
        if (alertDiv.parentNode) {
            alertDiv.remove();
        }
    }, 5000);
}

// Check for existing login on page load
function checkExistingLogin() {
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
        currentUser = JSON.parse(savedUser);
        updateUIAfterLogin();
    }
}

// Initialize login check
checkExistingLogin();
