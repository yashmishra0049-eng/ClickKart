import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { productApi } from '../api'
import ProductRow from '../components/ProductRow.jsx'
import { emojiFor } from '../utils/format'
import useTitle from '../utils/useTitle'

export default function Home() {
  useTitle('Shop everything you love')
  const [cats, setCats] = useState([])
  useEffect(() => {
    productApi.categories().then(setCats).catch(() => {})
  }, [])
  return (
    <>
      <section className="hero">
        <div className="hero-text">
          <span className="eyebrow">Festive sale is live</span>
          <h1>Everything you need, <em>one click</em> away.</h1>
          <p>Electronics, fashion, home essentials and more — with free shipping on orders over ₹499.</p>
          <div className="hero-cta">
            <Link to="/products" className="btn btn-accent btn-lg">Shop now</Link>
            <Link to="/products?sort=discount" className="btn btn-outline-light btn-lg">See top deals</Link>
          </div>
        </div>
        <div className="hero-art" aria-hidden="true">
          <span>🎧</span><span>👟</span><span>📱</span><span>☕</span>
        </div>
      </section>

      <ul className="perks">
        <li>🚚 Free delivery over ₹499</li>
        <li>↩️ Easy cancellations</li>
        <li>🔒 Secure JWT login</li>
        <li>⭐ Verified reviews</li>
      </ul>

      {cats.length > 0 && (
        <section className="section">
          <div className="section-head"><h2>Shop by category</h2></div>
          <div className="cat-tiles">
            {cats.map((c) => (
              <Link key={c.name} to={`/products?category=${encodeURIComponent(c.name)}`} className="cat-tile card">
                <span className="cat-emoji">{emojiFor(c.name)}</span>
                <strong>{c.name}</strong>
                <span className="muted small">{c.count} items</span>
              </Link>
            ))}
          </div>
        </section>
      )}

      <ProductRow title="Top deals" params={{ sort: 'discount' }} to="/products?sort=discount" />
      <ProductRow title="Top rated" params={{ sort: 'rating' }} to="/products?sort=rating" />
    </>
  )
}
