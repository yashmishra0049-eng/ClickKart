import { Link } from 'react-router-dom'
import useTitle from '../utils/useTitle'

export default function NotFound() {
  useTitle('Page not found')
  return (
    <div className="empty">
      <div className="empty-emoji">🧭</div>
      <h1>404 — page not found</h1>
      <p className="muted">The page you are looking for doesn’t exist.</p>
      <Link to="/" className="btn btn-primary">Go home</Link>
    </div>
  )
}
