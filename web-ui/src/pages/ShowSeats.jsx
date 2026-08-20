import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { createBooking, getSeats, getShow } from '../api.js'
import { getUser } from '../auth.js'
import SeatGrid from '../components/SeatGrid.jsx'

export default function ShowSeats() {
  const { showId } = useParams()
  const navigate = useNavigate()
  const user = getUser()
  const [show, setShow] = useState(null)
  const [seats, setSeats] = useState([])
  const [selected, setSelected] = useState([])
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    Promise.all([getShow(showId), getSeats(showId)])
      .then(([showDetails, seatList]) => {
        setShow(showDetails)
        setSeats(seatList)
      })
      .catch((err) => setError(err.message))
  }, [showId])

  const rows = useMemo(() => {
    const grouped = {}
    seats.forEach((seat) => {
      grouped[seat.rowLabel] = grouped[seat.rowLabel] || []
      grouped[seat.rowLabel].push(seat)
    })
    Object.values(grouped).forEach((row) => row.sort((a, b) => a.number - b.number))
    return Object.keys(grouped).sort().map((label) => ({ label, seats: grouped[label] }))
  }, [seats])

  function toggleSeat(seat) {
    if (seat.status !== 'AVAILABLE') {
      return
    }
    setSelected((current) => (
      current.includes(seat.id) ? current.filter((id) => id !== seat.id) : [...current, seat.id]
    ))
  }

  async function holdSeats() {
    setError('')
    if (selected.length === 0) {
      setError('Select at least one available seat.')
      return
    }
    setBusy(true)
    try {
      const booking = await createBooking({ showId, seatIds: selected })
      navigate(`/bookings/${booking.id}`)
    } catch (err) {
      setError(err.message)
      try {
        setSeats(await getSeats(showId))
      } catch {
        /* ignore */
      }
    } finally {
      setBusy(false)
    }
  }

  return (
    <section>
      <h1>{show?.movieTitle || 'Select seats'}</h1>
      {show && (
        <p className="muted">
          {show.screenName} · {new Date(show.startAt).toLocaleString()} · Rs {show.price} each
        </p>
      )}
      <SeatGrid rows={rows} selected={selected} onToggle={toggleSeat} />
      {error && <div className="error">{error}</div>}
      <div className="card">
        <div className="actions">
          <div>
            <label>Booking as</label>
            <strong>{user?.displayName}</strong>
            <div className="muted">{user?.email}</div>
          </div>
          <button className="primary" onClick={holdSeats} disabled={busy || selected.length === 0}>
            {busy ? 'Reserving...' : `Continue with ${selected.length || ''} seat(s)`}
          </button>
        </div>
        <p className="muted">We will reserve your seats for 10 minutes while you pay.</p>
      </div>
    </section>
  )
}
