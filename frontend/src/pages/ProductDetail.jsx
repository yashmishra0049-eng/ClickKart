import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { productApi } from '../api'
import ProductImage from '../components/ProductImage.jsx'
import Stars, { StarInput } from '../components/Stars.jsx'
import QtyStepper from '../components/QtyStepper.jsx'
import Spinner from '../components/Spinner.jsx'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { useToast } from '../context/ToastContext'
import { useWishlist } from '../context/WishlistContext'
import { dateTime, money } from '../utils/format'
import useTitle from '../utils/useTitle'

function Reviews({ product, reviews, onPosted }) {
  const { user } = useAuth()
  const toast = useToast()
  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')
  const [busy, setBusy] = useState(false)
  const dist = [5, 4, 3, 2, 1].map((n) => ({ n, c: reviews.filter((r) => r.rating === n).length }))

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    try {
      await productApi.addReview(product.id, { rating, comment: comment.trim() })
      toast.success('Thanks for your review!')
      setComment('')
      onPosted()
    } catch (err) {
      toast.error(err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="section reviews">
      <h2>Customer reviews</h2>
      <div className="reviews-grid">
        <div className="card pad">
          <div className="big-rating">{product.ratingCount ? product.rating.toFixed(1) : '–'}<span>/5</span></div>
          <Stars value={product.rating} count={product.ratingCount} size={18} />
          <div className="dist">
            {dist.map(({ n, c }) => (
              <div key={n} className="dist-row">
                <span>{n}★</span>
                <div className="bar"><i style={{ width: reviews.length ? `${(c / reviews.length) * 100}%` : 0 }} /></div>
                <span className="muted">{c}</span>
              </div>
            ))}
          </div>
        </div>
        <div>
          {user ? (
            <form className="card pad review-form" onSubmit={submit}>
              <h3>Write a review</h3>
              <StarInput value={rating} onChange={setRating} />
              <label className="visually-hidden" htmlFor="comment">Your review</label>
              <textarea id="comment" rows="3" maxLength={1000} placeholder="Share your experience…" value={comment} onChange={(e) => setComment(e.target.value)} />
              <button className="btn btn-primary" disabled={busy}>{busy ? 'Posting…' : 'Submit review'}</button>
            </form>
          ) : (
            <div className="card pad"><Link to="/login" state={{ from: `/product/${product.id}` }}>Log in</Link> to write a review.</div>
          )}
          <ul className="review-list">
            {reviews.length === 0 && <li className="muted">No reviews yet — be the first.</li>}
            {reviews.map((r) => (
              <li key={r.id} className="card pad">
                <div className="rv-head"><strong>{r.userName}</strong><Stars value={r.rating} /></div>
                {r.comment && <p>{r.comment}</p>}
                <span className="muted small">{dateTime(r.createdAt)}</span>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  )
}

export default function ProductDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { add, qtyOf } = useCart()
  const wishlist = useWishlist()
  const [product, setProduct] = useState(null)
  const [reviews, setReviews] = useState([])
  const [error, setError] = useState('')
  const [qty, setQty] = useState(1)
  useTitle(product?.name)

  const load = useCallback(() => {
    productApi.get(id).then(setProduct).catch((e) => setError(e.message))
    productApi.reviews(id).then(setReviews).catch(() => {})
  }, [id])
  useEffect(() => {
    setProduct(null)
    setError('')
    setQty(1)
    load()
  }, [load])

  if (error) return <div className="empty"><h2>{error}</h2><Link to="/products" className="btn btn-primary">Back to products</Link></div>
  if (!product) return <Spinner />

  const room = product.stock - qtyOf(product.id)
  const soldOut = product.stock <= 0
  const liked = wishlist.has(product.id)

  return (
    <>
      <nav className="crumbs" aria-label="Breadcrumb">
        <Link to="/">Home</Link> / <Link to={`/products?category=${encodeURIComponent(product.category)}`}>{product.category}</Link> / <span>{product.name}</span>
      </nav>
      <div className="detail">
        <div className="detail-media card"><ProductImage product={product} /></div>
        <div className="detail-info">
          <span className="pc-brand">{product.brand}</span>
          <h1>{product.name}</h1>
          <Stars value={product.rating} count={product.ratingCount} size={18} />
          <div className="price-block">
            <strong className="price-lg">{money(product.price)}</strong>
            {product.mrp > product.price && (
              <>
                <s className="mrp">{money(product.mrp)}</s>
                <span className="badge-off inline">{product.discountPercent}% off</span>
              </>
            )}
          </div>
          <p className="muted small">Inclusive of all taxes · Free delivery on orders over ₹499</p>
          <p className="desc">{product.description}</p>
          <p>{soldOut ? <span className="stock-out">Out of stock</span> : product.stock <= 5 ? <span className="stock-low">Hurry, only {product.stock} left!</span> : <span className="stock-ok">In stock</span>}</p>
          {!soldOut && room > 0 && (
            <div className="buy-row">
              <QtyStepper value={qty} max={room} onChange={setQty} />
              <button className="btn btn-accent btn-lg" onClick={() => add(product, qty)}>Add to cart</button>
              <button className="btn btn-primary btn-lg" onClick={async () => { if (await add(product, qty)) navigate('/checkout') }}>Buy now</button>
            </div>
          )}
          {!soldOut && room <= 0 && <p className="muted">You already have the maximum available quantity in your cart. <Link to="/cart">View cart</Link></p>}
          <button className="btn btn-ghost" onClick={() => wishlist.toggle(product)} aria-pressed={liked}>{liked ? '♥ In your wishlist' : '♡ Add to wishlist'}</button>
        </div>
      </div>
      <Reviews product={product} reviews={reviews} onPosted={load} />
    </>
  )
}
