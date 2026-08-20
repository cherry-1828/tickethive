import { useCallback, useEffect, useRef, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getBooking, payBooking } from '../api.js'
import Countdown from '../components/Countdown.jsx'

const LABEL = { HOLD: 'Reserved', CONFIRMED: 'Confirmed', EXPIRED: 'Expired', CANCELLED: 'Cancelled' }

export default function BookingDetail() {
  const { bookingId } = useParams()
  const [booking, setBooking] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [expired, setExpired] = useState(false)
  const payKey = useRef(crypto.randomUUID())

  const load = useCallback(async () => {
    const data = await getBooking(bookingId)
    setBooking(data)
    setExpired(data.status !== 'HOLD')
  }, [bookingId])

  useEffect(() => {
    load().catch((err) => setError(err.message))
  }, [load])

  async function pay() {
    setError('')
    setBusy(true)
    try {
      const confirmed = await payBooking(booking.id, payKey.current)
      setBooking(confirmed)
      setExpired(true)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  if (!booking) {
    return error ? <div className="error">{error}</div> : <p className="muted">Loading ticket...</p>
  }

  return (
    <section>
      <h1>{booking.status === 'CONFIRMED' ? 'Ticket confirmed' : booking.status === 'HOLD' ? 'Complete payment' : LABEL[booking.status]}</h1>
      {error && <div className="error">{error}</div>}
      {booking.status === 'CONFIRMED' && (
        <div className="ticket">
          <h2>TicketHive</h2>
          <p><strong>Movie:</strong> {booking.movieTitle}</p>
          <p><strong>Show:</strong> {booking.screenName} · {booking.startAt ? new Date(booking.startAt).toLocaleString() : ''}</p>
          <p><strong>Seats:</strong> {(booking.seatLabels || []).join(', ')}</p>
          <p><strong>Name:</strong> {booking.userName}</p>
          <p><strong>Amount:</strong> Rs {booking.amount}</p>
          <p className="success">Payment successful. Enjoy the show!</p>
        </div>
      )}
      {booking.status === 'HOLD' && (
        <div className="card">
          <p><strong>{booking.movieTitle}</strong></p>
          <p>Seats held: <strong>{(booking.seatLabels || []).join(', ')}</strong></p>
          <p>Amount: <strong>Rs {booking.amount}</strong></p>
          <p className="muted">Please pay within 10 minutes. After that the seats go back on sale.</p>
          {!expired && booking.holdExpiresAt && (
            <Countdown expiresAt={booking.holdExpiresAt} onExpire={() => setExpired(true)} />
          )}
          {expired && <p className="error">Reservation expired. Please pick seats again.</p>}
          <div className="actions" style={{ marginTop: 16 }}>
            <button className="primary" onClick={pay} disabled={busy || expired}>
              {busy ? 'Paying...' : 'Pay now'}
            </button>
            <Link className="secondary" to="/" style={{ padding: '11px 18px', display: 'inline-block' }}>Back to movies</Link>
          </div>
        </div>
      )}
      {(booking.status === 'EXPIRED' || booking.status === 'CANCELLED') && (
        <div className="card">
          <p>This booking is <strong>{(LABEL[booking.status] || booking.status).toLowerCase()}</strong>.</p>
          <Link className="primary" to="/">Pick seats again</Link>
        </div>
      )}
    </section>
  )
}
