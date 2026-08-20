import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getMyBookings } from '../api.js'

const LABEL = { HOLD: 'Reserved', CONFIRMED: 'Confirmed', EXPIRED: 'Expired', CANCELLED: 'Cancelled' }

export default function MyBookings() {
  const [bookings, setBookings] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    getMyBookings().then(setBookings).catch((err) => setError(err.message))
  }, [])

  return (
    <section>
      <div className="hero">
        <div>
          <h1>My bookings</h1>
          <p className="muted">Your reserved and confirmed tickets.</p>
        </div>
      </div>
      {error && <div className="error">{error}</div>}
      {bookings.length === 0 && !error && <div className="empty">No tickets yet. Book a movie to see it here.</div>}
      <div className="ticket-grid">
        {bookings.map((item) => (
          <Link key={item.id} to={`/bookings/${item.id}`} className="ticket-card">
            <span className={`badge ${item.status}`}>{LABEL[item.status] || item.status}</span>
            <h3>{item.movieTitle || 'Movie'}</h3>
            <p className="muted">{item.screenName} · {item.startAt ? new Date(item.startAt).toLocaleString() : ''}</p>
            <p><strong>Seats:</strong> {(item.seatLabels || []).join(', ') || item.seatIds?.length}</p>
            <p><strong>Rs {item.amount}</strong></p>
          </Link>
        ))}
      </div>
    </section>
  )
}
