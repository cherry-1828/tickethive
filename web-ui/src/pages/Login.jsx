import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { login } from '../api.js'
import { setSession } from '../auth.js'

const HINTS = [
  { label: 'Admin', email: 'admin@tickethive.com', password: 'admin123', note: 'Manage movies, users, and all bookings' },
  { label: 'Rahul', email: 'rahul@example.com', password: 'rahul123', note: 'Browse movies and book seats' },
  { label: 'Priya', email: 'priya@example.com', password: 'priya123', note: 'Browse movies and book seats' }
]

export default function Login() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('rahul@example.com')
  const [password, setPassword] = useState('rahul123')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      const result = await login(email, password)
      setSession(result.token, result.user)
      navigate(result.user.role === 'ADMIN' ? '/admin/movies' : '/')
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="login-wrap">
      <div className="login-card">
        <div className="login-kicker">Cinema booking</div>
        <h1>TicketHive</h1>
        <p className="muted">Sign in as a guest to book seats, or as admin to run the catalogue.</p>
        <form onSubmit={submit}>
          <div>
            <label htmlFor="email">Email</label>
            <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div>
            <label htmlFor="password">Password</label>
            <input id="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>
          {error && <div className="error">{error}</div>}
          <button className="primary" type="submit" disabled={busy}>{busy ? 'Signing in...' : 'Sign in'}</button>
        </form>
        <div className="hint-grid">
          {HINTS.map((hint) => (
            <button
              key={hint.email}
              type="button"
              className="hint-card"
              onClick={() => { setEmail(hint.email); setPassword(hint.password) }}
            >
              <strong>{hint.label}</strong>
              <span>{hint.email} · {hint.password}</span>
              <span className="hint-note">{hint.note}</span>
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
