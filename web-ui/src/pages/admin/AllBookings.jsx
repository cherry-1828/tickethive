import { useEffect, useState } from 'react'
import { getAllBookings } from '../../api.js'

const LABEL = { HOLD: 'Reserved', CONFIRMED: 'Confirmed', EXPIRED: 'Expired', CANCELLED: 'Cancelled' }

export default function AllBookings() {
  const [bookings, setBookings] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    getAllBookings().then(setBookings).catch((err) => setError(err.message))
  }, [])

  return (
    <section>
      <div className="hero">
        <div>
          <h1>All bookings</h1>
          <p className="muted">Every reservation across users.</p>
        </div>
      </div>
      {error && <div className="error">{error}</div>}
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>User</th><th>Movie</th><th>Show</th><th>Seats</th><th>Amount</th><th>Status</th></tr>
          </thead>
          <tbody>
            {bookings.map((item) => (
              <tr key={item.id}>
                <td>{item.userName}<div className="muted">{item.userEmail}</div></td>
                <td>{item.movieTitle}</td>
                <td>{item.screenName}<div className="muted">{item.startAt ? new Date(item.startAt).toLocaleString() : ''}</div></td>
                <td>{(item.seatLabels || []).join(', ')}</td>
                <td>Rs {item.amount}</td>
                <td><span className={`badge ${item.status}`}>{LABEL[item.status] || item.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
        {bookings.length === 0 && <div className="empty">No bookings yet.</div>}
      </div>
    </section>
  )
}
