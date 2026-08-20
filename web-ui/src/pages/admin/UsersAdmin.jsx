import { useEffect, useState } from 'react'
import { getUsers } from '../../api.js'

export default function UsersAdmin() {
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    getUsers().then(setUsers).catch((err) => setError(err.message))
  }, [])

  return (
    <section>
      <div className="hero">
        <div>
          <h1>Users</h1>
          <p className="muted">Accounts that can sign in to TicketHive.</p>
        </div>
      </div>
      {error && <div className="error">{error}</div>}
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Name</th><th>Email</th><th>Role</th><th>Joined</th></tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id}>
                <td>{user.displayName}</td>
                <td>{user.email}</td>
                <td><span className="role-pill">{user.role}</span></td>
                <td className="muted">{user.createdAt ? new Date(user.createdAt).toLocaleString() : ''}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
