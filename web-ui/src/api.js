import { clearSession, getToken } from './auth.js'

const SHOW_API = import.meta.env.VITE_SHOW_API || 'http://localhost:8081'
const BOOKING_API = import.meta.env.VITE_BOOKING_API || 'http://localhost:8182'

function correlationId() {
  return crypto.randomUUID()
}

async function request(url, options = {}) {
  const token = getToken()
  const res = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'X-Correlation-Id': correlationId(),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {})
    }
  })
  if (res.status === 204) {
    return null
  }
  const body = await res.json().catch(() => ({}))
  if (res.status === 401) {
    clearSession()
    if (!window.location.pathname.startsWith('/login')) {
      window.location.href = '/login'
    }
  }
  if (!res.ok) {
    const err = new Error(body.message || `Request failed (${res.status})`)
    err.status = res.status
    err.body = body
    throw err
  }
  return body
}

export function login(email, password) {
  return request(`${BOOKING_API}/api/v1/auth/login`, {
    method: 'POST',
    body: JSON.stringify({ email, password })
  })
}

export function getMovies() {
  return request(`${SHOW_API}/api/v1/movies`)
}

export function getShows(movieId) {
  return request(`${SHOW_API}/api/v1/movies/${movieId}/shows`)
}

export function getShow(showId) {
  return request(`${SHOW_API}/api/v1/shows/${showId}`)
}

export function getSeats(showId) {
  return request(`${SHOW_API}/api/v1/shows/${showId}/seats`)
}

export function createMovie(payload) {
  return request(`${SHOW_API}/api/v1/admin/movies`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function updateMovie(id, payload) {
  return request(`${SHOW_API}/api/v1/admin/movies/${id}`, {
    method: 'PUT',
    body: JSON.stringify(payload)
  })
}

export function deleteMovie(id) {
  return request(`${SHOW_API}/api/v1/admin/movies/${id}`, { method: 'DELETE' })
}

export function createShow(movieId, payload) {
  return request(`${SHOW_API}/api/v1/admin/movies/${movieId}/shows`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function createBooking(payload) {
  return request(`${BOOKING_API}/api/v1/bookings`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function payBooking(bookingId, idempotencyKey) {
  return request(`${BOOKING_API}/api/v1/bookings/${bookingId}/pay`, {
    method: 'POST',
    headers: idempotencyKey ? { 'Idempotency-Key': idempotencyKey } : {}
  })
}

export function getMyBookings() {
  return request(`${BOOKING_API}/api/v1/bookings/me`)
}

export function getBooking(bookingId) {
  return request(`${BOOKING_API}/api/v1/bookings/${bookingId}`)
}

export function getAllBookings() {
  return request(`${BOOKING_API}/api/v1/admin/bookings`)
}

export function getUsers() {
  return request(`${BOOKING_API}/api/v1/admin/users`)
}
