const API_URL = '/api/v1/bus-bookings';

const $ = (id) => document.getElementById(id);
const form = $('bookingForm');
let allBookings = [];

// ---------- helpers ----------
function todayStr() {
  const d = new Date();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${m}-${day}`;
}

function escapeHtml(v) {
  return String(v ?? '').replace(/[&<>"']/g, (c) =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function showAlert(message, type = 'success') {
  const box = $('alertBox');
  box.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">
      ${escapeHtml(message)}<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
  window.scrollTo({ top: 0, behavior: 'smooth' });
  setTimeout(() => { box.innerHTML = ''; }, 6000);
}

function setLoading(on) { $('loader').style.display = on ? 'inline-block' : 'none'; }

/** Calls the API. Handles 204 (no body) and JSON error bodies. */
async function apiRequest(url, options = {}) {
  const response = await fetch(url, options);
  if (response.status === 204) return null;
  let data = null;
  const text = await response.text();
  if (text) { try { data = JSON.parse(text); } catch (e) { data = null; } }
  if (!response.ok) {
    let msg = (data && data.message) || `Request failed (HTTP ${response.status})`;
    if (data && data.details) msg += ': ' + Object.values(data.details).join('; ');
    throw new Error(msg);
  }
  return data;
}

// ---------- rendering ----------
function renderTable(list, emptyMsg = 'No bookings found.') {
  const body = $('bookingTableBody');
  if (!list.length) {
    body.innerHTML = `<tr><td colspan="9" class="text-center text-muted py-4">${escapeHtml(emptyMsg)}</td></tr>`;
    return;
  }
  body.innerHTML = list.map((b) => `
    <tr>
      <td>${b.bookingId}</td>
      <td>${escapeHtml(b.passengerName)}</td>
      <td>${escapeHtml(b.busNumber)}</td>
      <td>${escapeHtml(b.source)}</td>
      <td>${escapeHtml(b.destination)}</td>
      <td>${escapeHtml(b.travelDate)}</td>
      <td>${b.seatNumber}</td>
      <td>${Number(b.ticketFare).toFixed(2)}</td>
      <td class="text-nowrap">
        <button class="btn btn-sm btn-outline-primary" data-action="edit" data-id="${b.bookingId}">Edit</button>
        <button class="btn btn-sm btn-outline-danger" data-action="cancel" data-id="${b.bookingId}">Cancel</button>
      </td>
    </tr>`).join('');
}

function updateStats() {
  const today = todayStr();
  $('statTotal').textContent = allBookings.length;
  $('statToday').textContent = allBookings.filter((b) => b.travelDate === today).length;
  $('statUpcoming').textContent = allBookings.filter((b) => b.travelDate > today).length;
}

// ---------- data loading ----------
async function loadAll(showTitle = true) {
  setLoading(true);
  try {
    allBookings = await apiRequest(API_URL);
    renderTable(allBookings);
    updateStats();
    if (showTitle) $('tableTitle').textContent = 'All Bookings';
  } catch (e) {
    showAlert(e.message, 'danger');
  } finally { setLoading(false); }
}

async function runReport(path, params, title, emptyMsg) {
  setLoading(true);
  try {
    const data = await apiRequest(`${API_URL}/reports/${path}?${new URLSearchParams(params)}`);
    $('tableTitle').textContent = title;
    renderTable(data, emptyMsg);
  } catch (e) {
    showAlert(e.message, 'danger');
  } finally { setLoading(false); }
}

// ---------- form ----------
function clearValidation() {
  form.querySelectorAll('.form-control').forEach((el) => el.classList.remove('is-invalid'));
}

function validateForm() {
  clearValidation();
  let ok = true;
  const mark = (id, bad, msg) => {
    if (bad) { $(id).classList.add('is-invalid'); ok = false; if (msg) $('destFeedback').textContent = msg; }
  };
  const v = (id) => $(id).value.trim();
  mark('passengerName', !v('passengerName'));
  mark('busNumber', !v('busNumber'));
  mark('source', !v('source'));
  mark('destination', !v('destination'));
  if (v('source') && v('destination') && v('source').toLowerCase() === v('destination').toLowerCase()) {
    mark('destination', true, 'Source and destination must be different.');
  } else { $('destFeedback').textContent = 'Destination is required.'; }
  mark('travelDate', !v('travelDate') || v('travelDate') < todayStr());
  const seat = Number(v('seatNumber'));
  mark('seatNumber', !Number.isInteger(seat) || seat < 1 || seat > 50);
  mark('ticketFare', !(Number(v('ticketFare')) > 0));
  return ok;
}

function resetForm() {
  form.reset();
  clearValidation();
  $('bookingId').value = '';
  $('formTitle').textContent = 'Add New Booking';
  $('submitBtn').textContent = 'Book Ticket';
  $('destFeedback').textContent = 'Destination is required.';
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  if (!validateForm()) return;
  const id = $('bookingId').value;
  const payload = {
    passengerName: $('passengerName').value.trim(),
    busNumber: $('busNumber').value.trim(),
    source: $('source').value.trim(),
    destination: $('destination').value.trim(),
    travelDate: $('travelDate').value,
    seatNumber: Number($('seatNumber').value),
    ticketFare: Number($('ticketFare').value)
  };
  setLoading(true);
  try {
    await apiRequest(id ? `${API_URL}/${id}` : API_URL, {
      method: id ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    showAlert(id ? 'Booking updated successfully.' : 'Ticket booked successfully.');
    resetForm();
    await loadAll();
  } catch (err) {
    showAlert(err.message, 'danger');
  } finally { setLoading(false); }
});

$('resetBtn').addEventListener('click', resetForm);

// ---------- table actions ----------
$('bookingTableBody').addEventListener('click', async (e) => {
  const btn = e.target.closest('button[data-action]');
  if (!btn) return;
  const id = btn.dataset.id;
  if (btn.dataset.action === 'edit') {
    try {
      const b = await apiRequest(`${API_URL}/${id}`);
      $('bookingId').value = b.bookingId;
      $('passengerName').value = b.passengerName;
      $('busNumber').value = b.busNumber;
      $('source').value = b.source;
      $('destination').value = b.destination;
      $('travelDate').value = b.travelDate;
      $('seatNumber').value = b.seatNumber;
      $('ticketFare').value = b.ticketFare;
      $('formTitle').textContent = `Edit Booking #${b.bookingId}`;
      $('submitBtn').textContent = 'Update Ticket';
      $('bookingFormCard').scrollIntoView({ behavior: 'smooth' });
    } catch (err) { showAlert(err.message, 'danger'); }
  } else if (btn.dataset.action === 'cancel') {
    if (!confirm(`Cancel booking #${id}? This cannot be undone.`)) return;
    setLoading(true);
    try {
      const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
      if (!response.ok) {   // 204 has no body, so never call response.json() here
        let msg = `Cancel failed (HTTP ${response.status})`;
        try { msg = (await response.json()).message || msg; } catch (x) { /* no body */ }
        throw new Error(msg);
      }
      showAlert(`Booking #${id} cancelled.`);
      if ($('bookingId').value === id) resetForm();
      await loadAll();
    } catch (err) {
      showAlert(err.message, 'danger');
    } finally { setLoading(false); }
  }
});

// ---------- reports ----------
$('routeBtn').addEventListener('click', () => {
  const source = $('rSource').value.trim();
  const dest = $('rDest').value.trim();
  if (!source || !dest) return showAlert('Enter both source and destination.', 'warning');
  runReport('route', { source, dest }, `Route: ${source} → ${dest}`, 'No bookings found for this route.');
});

$('dateBtn').addEventListener('click', () => {
  const travelDate = $('rDate').value;
  if (!travelDate) return showAlert('Select a travel date.', 'warning');
  runReport('date', { travelDate }, `Travel date: ${travelDate}`, 'No bookings found for this date.');
});

$('passengerBtn').addEventListener('click', () => {
  const passengerName = $('rPassenger').value.trim();
  if (!passengerName) return showAlert('Enter a passenger name.', 'warning');
  runReport('passenger', { passengerName }, `Passenger: ${passengerName}`, 'No bookings found for this passenger.');
});

$('showAllBtn').addEventListener('click', () => {
  ['rSource', 'rDest', 'rDate', 'rPassenger'].forEach((id) => { $(id).value = ''; });
  loadAll();
});

// ---------- init ----------
$('travelDate').min = todayStr();
loadAll();
