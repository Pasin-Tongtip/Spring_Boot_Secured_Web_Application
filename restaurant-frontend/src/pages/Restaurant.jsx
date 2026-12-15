import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function Restaurant() {
  const [restaurants, setRestaurants] = useState([])
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    async function init() {
      try {
        // 1. Validate user is logged in
        const me = await api.get('/api/auth/me')
        setUser(me.data)

        // 2. Fetch restaurants
        const res = await api.get('/api/restaurants')
        setRestaurants(res.data.content)

      } catch (err) {
        console.error(err)
        if (err?.response?.status === 401) {
          navigate('/login') // if not authenticated, go to login
        } else {
          setError(
            err?.response?.data ||
            err?.message ||
            'Failed to load restaurants.'
          )
        }
      } finally {
        setLoading(false)
      }
    }

    init()
  }, [navigate])

  async function handleLogout() {
    try {
      await api.post('/api/auth/logout')
    } catch (err) {
      console.error(err)
    }
    navigate('/login')
  }

  if (loading) {
    return <div style={{ padding: '2rem' }}>Loading...</div>
  }

  if (error) {
    return (
      <div style={{ padding: '2rem', color: 'red' }}>
        <p>{String(error)}</p>
        <button onClick={() => navigate('/login')}>Back to Login</button>
      </div>
    )
  }

  return (
    <div style={{ padding: '2rem' }}>
      <h1>Restaurant List</h1>
      <p>Welcome, <strong>{user?.username}</strong> ({user?.role})</p>

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
        {user?.role === 'ROLE_ADMIN' && (
          <button onClick={() => navigate('/restaurant/add')}>
            Add Restaurant
          </button>
        )}
        <button onClick={handleLogout}>
          Logout
        </button>
      </div>
      
      <table border="1" cellPadding="8" style={{ marginTop: '1rem', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ background: '#eee' }}>
            <th>Name</th>
            <th>Rating</th>
            <th>Location</th>
          </tr>
        </thead>
        <tbody>
          {restaurants.map((r, idx) => (
            <tr key={idx}>
              <td>{r.name}</td>
              <td>{r.rating}</td>
              <td>{r.location}</td>
            </tr>
          ))}
        </tbody>
      </table>

    </div>
  )
}
