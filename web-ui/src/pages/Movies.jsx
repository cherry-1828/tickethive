import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getMovies, getShows } from '../api.js'

export default function Movies() {
  const navigate = useNavigate()
  const [movies, setMovies] = useState([])
  const [showsByMovie, setShowsByMovie] = useState({})
  const [error, setError] = useState('')

  useEffect(() => {
    getMovies()
      .then(async (list) => {
        setMovies(list)
        const entries = await Promise.all(list.map(async (movie) => [movie.id, await getShows(movie.id)]))
        setShowsByMovie(Object.fromEntries(entries))
      })
      .catch((err) => setError(err.message))
  }, [])

  return (
    <section>
      <div className="hero">
        <div>
          <h1>Now showing</h1>
          <p className="muted">Pick a movie and showtime, then choose your seats.</p>
        </div>
      </div>
      {error && <div className="error">{error}</div>}
      {movies.length === 0 && !error && <div className="empty">No movies yet. Ask an admin to add the catalogue.</div>}
      <div className="grid">
        {movies.map((movie) => (
          <article key={movie.id} className="card movie-card">
            <div
              className="poster"
              style={movie.posterUrl ? { backgroundImage: `url(${movie.posterUrl})`, backgroundSize: 'cover' } : undefined}
            >
              {movie.title}
            </div>
            <div className="movie-body">
              <p className="muted">{movie.language} · {movie.durationMinutes} min</p>
              {(showsByMovie[movie.id] || []).map((show) => (
                <button
                  key={show.id}
                  className="show-btn"
                  onClick={() => navigate(`/movies/${movie.id}/shows/${show.id}`)}
                >
                  <strong>{show.screenName}</strong>
                  <div className="muted">
                    {new Date(show.startAt).toLocaleString()} · Rs {show.price}
                  </div>
                </button>
              ))}
              {(showsByMovie[movie.id] || []).length === 0 && <p className="muted">No showtimes yet.</p>}
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}
