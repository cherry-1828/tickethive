import { NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { clearSession, getUser, isAdmin } from './auth.js'
import Login from './pages/Login.jsx'
import Movies from './pages/Movies.jsx'
import ShowSeats from './pages/ShowSeats.jsx'
import MyBookings from './pages/MyBookings.jsx'
import BookingDetail from './pages/BookingDetail.jsx'
import MoviesAdmin from './pages/admin/MoviesAdmin.jsx'
import AllBookings from './pages/admin/AllBookings.jsx'
import UsersAdmin from './pages/admin/UsersAdmin.jsx'

function RequireAuth({ children, admin }) {
  const user = getUser()
  if (!user) {
    return <Navigate to="/login" replace />
  }
  if (admin && !isAdmin(user)) {
    return <Navigate to="/" replace />
  }
  if (!admin && isAdmin(user) && window.location.pathname === '/') {
    return <Navigate to="/admin/movies" replace />
  }
  return children
}

function Layout({ children }) {
  const navigate = useNavigate()
  const user = getUser()
  const admin = isAdmin(user)

  function logout() {
    clearSession()
    navigate('/login')
  }

  return (
    <div className="app">
      <header className="topbar">
        <NavLink to={admin ? '/admin/movies' : '/'} className="brand">TicketHive</NavLink>
        <nav>
          {admin ? (
            <>
              <NavLink to="/admin/movies">Movies</NavLink>
              <NavLink to="/admin/bookings">All bookings</NavLink>
              <NavLink to="/admin/users">Users</NavLink>
            </>
          ) : (
            <>
              <NavLink to="/">Movies</NavLink>
              <NavLink to="/my-bookings">My bookings</NavLink>
            </>
          )}
          <span className="user-chip">
            <span className="role-pill">{user?.role}</span>
            {user?.displayName}
          </span>
          <button className="linkish" type="button" onClick={logout}>Logout</button>
        </nav>
      </header>
      <main className="page">{children}</main>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<RequireAuth><Layout><Movies /></Layout></RequireAuth>} />
      <Route path="/movies/:movieId/shows/:showId" element={<RequireAuth><Layout><ShowSeats /></Layout></RequireAuth>} />
      <Route path="/my-bookings" element={<RequireAuth><Layout><MyBookings /></Layout></RequireAuth>} />
      <Route path="/bookings/:bookingId" element={<RequireAuth><Layout><BookingDetail /></Layout></RequireAuth>} />
      <Route path="/admin/movies" element={<RequireAuth admin><Layout><MoviesAdmin /></Layout></RequireAuth>} />
      <Route path="/admin/bookings" element={<RequireAuth admin><Layout><AllBookings /></Layout></RequireAuth>} />
      <Route path="/admin/users" element={<RequireAuth admin><Layout><UsersAdmin /></Layout></RequireAuth>} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
