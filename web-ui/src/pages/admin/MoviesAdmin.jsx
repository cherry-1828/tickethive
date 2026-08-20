import { useEffect, useState } from 'react'
import { createMovie, createShow, deleteMovie, getMovies, getShows, updateMovie } from '../../api.js'

const emptyMovie = { title: '', language: 'Hindi', durationMinutes: 150, posterUrl: '' }

export default function MoviesAdmin() {
  const [movies, setMovies] = useState([])
  const [showsByMovie, setShowsByMovie] = useState({})
  const [form, setForm] = useState(emptyMovie)
  const [editingId, setEditingId] = useState(null)
  const [showForm, setShowForm] = useState({ movieId: '', screenName: 'Screen 1', startAt: '', price: 200 })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function reload() {
    const list = await getMovies()
    setMovies(list)
    const entries = await Promise.all(list.map(async (movie) => [movie.id, await getShows(movie.id)]))
    setShowsByMovie(Object.fromEntries(entries))
  }

  useEffect(() => {
    reload().catch((err) => setError(err.message))
  }, [])

  async function saveMovie(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      const payload = {
        ...form,
        durationMinutes: Number(form.durationMinutes),
        posterUrl: form.posterUrl || null
      }
      if (editingId) {
        await updateMovie(editingId, payload)
      } else {
        await createMovie(payload)
      }
      setForm(emptyMovie)
      setEditingId(null)
      await reload()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  async function removeMovie(id) {
    if (!window.confirm('Delete this movie and its showtimes?')) {
      return
    }
    setError('')
    try {
      await deleteMovie(id)
      await reload()
    } catch (err) {
      setError(err.message)
    }
  }

  async function addShow(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await createShow(showForm.movieId, {
        screenName: showForm.screenName,
        startAt: new Date(showForm.startAt).toISOString(),
        price: Number(showForm.price)
      })
      setShowForm({ ...showForm, startAt: '' })
      await reload()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section>
      <div className="hero">
        <div>
          <h1>Manage movies</h1>
          <p className="muted">Add films and showtimes. Seats A1–A6 and B1–B6 are created automatically.</p>
        </div>
      </div>
      {error && <div className="error">{error}</div>}

      <div className="card" style={{ marginBottom: 18 }}>
        <h2>{editingId ? 'Edit movie' : 'Add movie'}</h2>
        <form className="form-grid" onSubmit={saveMovie}>
          <div>
            <label>Title</label>
            <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div>
            <label>Language</label>
            <input value={form.language} onChange={(e) => setForm({ ...form, language: e.target.value })} required />
          </div>
          <div>
            <label>Duration (min)</label>
            <input type="number" min="1" value={form.durationMinutes} onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })} required />
          </div>
          <div>
            <label>Poster URL</label>
            <input value={form.posterUrl} onChange={(e) => setForm({ ...form, posterUrl: e.target.value })} />
          </div>
          <div className="actions">
            <button className="primary" disabled={busy}>{editingId ? 'Update' : 'Add movie'}</button>
            {editingId && <button type="button" className="ghost" onClick={() => { setEditingId(null); setForm(emptyMovie) }}>Cancel</button>}
          </div>
        </form>
      </div>

      <div className="card" style={{ marginBottom: 18 }}>
        <h2>Add showtime</h2>
        <form className="form-grid" onSubmit={addShow}>
          <div>
            <label>Movie</label>
            <select value={showForm.movieId} onChange={(e) => setShowForm({ ...showForm, movieId: e.target.value })} required>
              <option value="">Select movie</option>
              {movies.map((movie) => <option key={movie.id} value={movie.id}>{movie.title}</option>)}
            </select>
          </div>
          <div>
            <label>Screen</label>
            <input value={showForm.screenName} onChange={(e) => setShowForm({ ...showForm, screenName: e.target.value })} required />
          </div>
          <div>
            <label>Start</label>
            <input type="datetime-local" value={showForm.startAt} onChange={(e) => setShowForm({ ...showForm, startAt: e.target.value })} required />
          </div>
          <div>
            <label>Price (Rs)</label>
            <input type="number" min="1" value={showForm.price} onChange={(e) => setShowForm({ ...showForm, price: e.target.value })} required />
          </div>
          <div className="actions">
            <button className="primary" disabled={busy}>Add showtime</button>
          </div>
        </form>
      </div>

      <div className="card table-wrap">
        <h2>Catalogue</h2>
        <table>
          <thead>
            <tr><th>Movie</th><th>Language</th><th>Runtime</th><th>Showtimes</th><th></th></tr>
          </thead>
          <tbody>
            {movies.map((movie) => (
              <tr key={movie.id}>
                <td>{movie.title}</td>
                <td>{movie.language}</td>
                <td>{movie.durationMinutes} min</td>
                <td>
                  {(showsByMovie[movie.id] || []).map((show) => (
                    <div key={show.id} className="muted">{show.screenName} · {new Date(show.startAt).toLocaleString()} · Rs {show.price}</div>
                  ))}
                </td>
                <td>
                  <div className="actions">
                    <button type="button" className="ghost" onClick={() => { setEditingId(movie.id); setForm({ title: movie.title, language: movie.language, durationMinutes: movie.durationMinutes, posterUrl: movie.posterUrl || '' }) }}>Edit</button>
                    <button type="button" className="secondary" onClick={() => removeMovie(movie.id)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
