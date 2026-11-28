import { useEffect, useState } from 'react'
import { Link, Outlet, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { productApi } from '../api'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { useWishlist } from '../context/WishlistContext'
import { useTheme } from '../context/ThemeContext'
import { emojiFor } from '../utils/format'

function Navbar() {
  const { user, isAdmin, logout } = useAuth()
  const { cart } = useCart()
  const wishlist = useWishlist()
  const { theme, toggle } = useTheme()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const location = useLocation()
  const [q, setQ] = useState(params.get('q') || '')
  const [cats, setCats] = useState([])
  const [menu, setMenu] = useState(false)

  useEffect(() => {
    productApi.categories().then(setCats).catch(() => {})
  }, [])
  useEffect(() => { setMenu(false) }, [location.pathname])

  const submit = (e) => {
    e.preventDefault()
    navigate(`/products?q=${encodeURIComponent(q.trim())}`)
  }

  return (
    <header className="navbar">
      <div className="nav-main container">
        <Link to="/" className="logo" aria-label="ClickKart home">
          <span className="logo-mark">C</span>lick<b>Kart</b>
        </Link>
        <form className="search" role="search" onSubmit={submit}>
          <label className="visually-hidden" htmlFor="search">Search products</label>
          <input id="search" value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search for products, brands and more" />
          <button className="btn btn-accent" type="submit" aria-label="Search">🔍</button>
        </form>
        <nav className="nav-actions">
          <button className="icon-btn" onClick={toggle} aria-label="Toggle dark mode" title="Toggle theme">
            {theme === 'dark' ? '☀️' : '🌙'}
          </button>
          <Link to="/wishlist" className="icon-btn" aria-label="Wishlist">
            ♥{wishlist.items.length > 0 && <span className="dot">{wishlist.items.length}</span>}
          </Link>
          <Link to="/cart" className="icon-btn" aria-label={`Cart, ${cart.totalItems} items`}>
            🛒{cart.totalItems > 0 && <span className="dot">{cart.totalItems}</span>}
          </Link>
          {user ? (
            <div className="account">
              <button className="btn btn-ghost-light" onClick={() => setMenu((m) => !m)} aria-expanded={menu} aria-haspopup="true">
                Hi, {user.name.split(' ')[0]} ▾
              </button>
              {menu && (
                <div className="dropdown">
                  <Link to="/orders">My orders</Link>
                  <Link to="/wishlist">Wishlist</Link>
                  {isAdmin && <Link to="/admin">Admin dashboard</Link>}
                  <button onClick={() => { logout(); navigate('/') }}>Log out</button>
                </div>
              )}
            </div>
          ) : (
            <Link to="/login" className="btn btn-ghost-light">Login</Link>
          )}
        </nav>
      </div>
      <div className="nav-cats">
        <div className="container cat-scroll">
          <Link to="/products">All</Link>
          {cats.map((c) => (
            <Link key={c.name} to={`/products?category=${encodeURIComponent(c.name)}`}>
              {emojiFor(c.name)} {c.name}
            </Link>
          ))}
        </div>
      </div>
    </header>
  )
}

function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-grid">
        <div>
          <div className="logo"><span className="logo-mark">C</span>lick<b>Kart</b></div>
          <p className="muted">A full-stack e-commerce demo built with Spring Boot, MySQL and React.</p>
        </div>
        <div>
          <h4>Shop</h4>
          <Link to="/products">All products</Link>
          <Link to="/products?sort=discount">Top deals</Link>
          <Link to="/products?sort=rating">Top rated</Link>
        </div>
        <div>
          <h4>Account</h4>
          <Link to="/orders">Orders</Link>
          <Link to="/wishlist">Wishlist</Link>
          <Link to="/cart">Cart</Link>
        </div>
      </div>
      <div className="container footer-bottom">Demo project · no real payments or deliveries · © {new Date().getFullYear()} ClickKart</div>
    </footer>
  )
}

export default function Layout() {
  const location = useLocation()
  useEffect(() => { window.scrollTo(0, 0) }, [location.pathname])
  return (
    <>
      <a href="#main" className="skip-link">Skip to content</a>
      <Navbar />
      <main id="main" className="container page">
        <Outlet />
      </main>
      <Footer />
    </>
  )
}
