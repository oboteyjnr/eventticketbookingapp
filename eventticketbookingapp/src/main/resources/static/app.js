const state = {
    token: localStorage.getItem('etba_token') || '',
    user: JSON.parse(localStorage.getItem('etba_user') || 'null'),
    events: [],
};

const elements = {
    eventsGrid: document.getElementById('eventsGrid'),
    bookingsList: document.getElementById('bookingsList'),
    adminSummary: document.getElementById('adminSummary'),
    sessionInfo: document.getElementById('sessionInfo'),
    toastHost: document.getElementById('toastHost'),
};

function showToast(message, variant = 'primary') {
    const toastId = `toast-${Date.now()}`;
    const toastMarkup = `
        <div id="${toastId}" class="toast align-items-center text-bg-${variant} border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>`;
    elements.toastHost.insertAdjacentHTML('beforeend', toastMarkup);
    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, { delay: 3200 });
    toast.show();
    toastElement.addEventListener('hidden.bs.toast', () => toastElement.remove());
}

function authHeaders() {
    return state.token ? { Authorization: `Bearer ${state.token}` } : {};
}

function updateSessionInfo() {
    if (!state.user) {
        elements.sessionInfo.textContent = 'No active session.';
        return;
    }
    elements.sessionInfo.innerHTML = `
        <div class="fw-semibold text-white">${state.user.firstName} ${state.user.lastName}</div>
        <div class="card-meta">${state.user.email} · ${state.user.role}</div>`;
}

async function loadEvents() {
    const response = await fetch('/events');
    const events = await response.json();
    state.events = events;
    renderEvents();
}

function renderEvents() {
    if (!state.events.length) {
        elements.eventsGrid.innerHTML = '<div class="col-12"><div class="events-card">No events are available yet.</div></div>';
        return;
    }

    elements.eventsGrid.innerHTML = state.events.map((event) => `
        <div class="col-lg-4 col-md-6">
            <div class="events-card">
                <div class="d-flex justify-content-between align-items-start gap-3 mb-3">
                    <div>
                        <h3 class="h5 mb-1">${event.name}</h3>
                        <div class="card-meta">#${event.id} · ${event.location}</div>
                    </div>
                    <span class="badge text-bg-info">${event.availableTickets} left</span>
                </div>
                <p class="card-meta">${event.description || 'No description available.'}</p>
                <div class="d-flex justify-content-between align-items-center mt-4">
                    <span class="fw-semibold text-warning">$${Number(event.ticketPrice).toFixed(2)}</span>
                    <span class="card-meta">${new Date(event.eventDateTime).toLocaleString()}</span>
                </div>
            </div>
        </div>`).join('');
}

async function handleRegister(event) {
    event.preventDefault();
    const formData = new FormData(event.target);
    const payload = Object.fromEntries(formData.entries());
    payload.enabled = true;
    payload.role = 'USER';

    const response = await fetch('/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
    });

    const data = await response.json();
    if (!response.ok) {
        showToast(data.message || 'Registration failed', 'danger');
        return;
    }

    state.token = data.token;
    state.user = data.user;
    localStorage.setItem('etba_token', state.token);
    localStorage.setItem('etba_user', JSON.stringify(state.user));
    updateSessionInfo();
    showToast('Registration successful', 'success');
    event.target.reset();
    window.open('/dashboard.html', '_blank', 'noopener');
    await loadBookings();
}

async function handleLogin(event) {
    event.preventDefault();
    const formData = new FormData(event.target);
    const payload = Object.fromEntries(formData.entries());

    const response = await fetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
    });

    const data = await response.json();
    if (!response.ok) {
        showToast(data.message || 'Login failed', 'danger');
        return;
    }

    state.token = data.token;
    state.user = data.user;
    localStorage.setItem('etba_token', state.token);
    localStorage.setItem('etba_user', JSON.stringify(state.user));
    updateSessionInfo();
    showToast('Login successful', 'success');
    event.target.reset();
    window.open('/dashboard.html', '_blank', 'noopener');
    await loadBookings();
}

async function loadBookings() {
    if (!state.user) {
        elements.bookingsList.innerHTML = '<div class="mini-shell">Log in to see your bookings.</div>';
        return;
    }

    const response = await fetch(`/bookings/user/${state.user.id}`, {
        headers: { ...authHeaders() },
    });

    if (!response.ok) {
        elements.bookingsList.innerHTML = '<div class="mini-shell">Unable to load bookings.</div>';
        return;
    }

    const bookings = await response.json();
    if (!bookings.length) {
        elements.bookingsList.innerHTML = '<div class="mini-shell">No bookings yet.</div>';
        return;
    }

    elements.bookingsList.innerHTML = bookings.map((booking) => `
        <div class="booking-card">
            <div class="d-flex justify-content-between gap-3">
                <div>
                    <div class="fw-semibold text-white">Booking #${booking.id}</div>
                    <div class="card-meta">Event ${booking.eventId} · Quantity ${booking.quantity}</div>
                </div>
                <span class="badge text-bg-success">${booking.status}</span>
            </div>
            <div class="d-flex justify-content-between align-items-center mt-3">
                <span class="text-warning fw-semibold">$${Number(booking.totalPrice).toFixed(2)}</span>
                <span class="card-meta">${new Date(booking.bookedAt).toLocaleString()}</span>
            </div>
        </div>`).join('');
}

async function handleBooking(event) {
    event.preventDefault();
    if (!state.user || !state.token) {
        showToast('Please log in before booking tickets.', 'warning');
        return;
    }

    const formData = new FormData(event.target);
    const payload = {
        eventId: Number(formData.get('eventId')),
        userId: state.user.id,
        quantity: Number(formData.get('quantity')),
    };

    const response = await fetch('/bookings', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            ...authHeaders(),
        },
        body: JSON.stringify(payload),
    });

    const data = await response.json();
    if (!response.ok) {
        showToast(data.message || 'Booking failed', 'danger');
        return;
    }

    showToast('Booking created successfully', 'success');
    event.target.reset();
    await loadEvents();
    await loadBookings();
}

async function loadAdminSummary() {
    if (!state.user || state.user.role !== 'ADMIN') {
        elements.adminSummary.textContent = 'Admin access required.';
        showToast('Admin access required', 'warning');
        return;
    }

    const response = await fetch('/admin/summary', {
        headers: { ...authHeaders() },
    });

    const data = await response.json();
    if (!response.ok) {
        elements.adminSummary.textContent = data.message || 'Unable to load admin summary.';
        showToast(data.message || 'Unable to load admin summary', 'danger');
        return;
    }

    elements.adminSummary.innerHTML = `
        <div class="d-flex justify-content-between"><span>Events</span><strong>${data.events}</strong></div>
        <div class="d-flex justify-content-between mt-2"><span>Bookings</span><strong>${data.bookings}</strong></div>
        <div class="d-flex justify-content-between mt-2"><span>Users</span><strong>${data.users}</strong></div>`;
}

document.getElementById('registerForm').addEventListener('submit', handleRegister);
document.getElementById('loginForm').addEventListener('submit', handleLogin);
document.getElementById('bookingForm').addEventListener('submit', handleBooking);
document.getElementById('refreshBookings').addEventListener('click', loadBookings);
document.getElementById('loadAdminSummary').addEventListener('click', loadAdminSummary);

updateSessionInfo();
loadEvents().catch(() => showToast('Failed to load events', 'danger'));
loadBookings().catch(() => showToast('Failed to load bookings', 'danger'));