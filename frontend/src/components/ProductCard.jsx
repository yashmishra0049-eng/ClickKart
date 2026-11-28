import { Link } from 'react-router-dom'
import ProductImage from './ProductImage.jsx'
import Stars from './Stars.jsx'
import { money } from '../utils/format'
import { useCart } from '../context/CartContext'
import { useWishlist } from '../context/WishlistContext'

export default function ProductCard({ product }) {
  const { add, qtyOf } = useCart()
  const wishlist = useWishlist()
  const liked = wishlist.has(product.id)
  const soldOut = product.stock <= 0
  return (
    <article className="card product-card">
      <button
        className={`heart ${liked ? 'on' : ''}`}
        onClick={() => wishlist.toggle(product)}
        aria-label={liked ? 'Remove from wishlist' : 'Add to wishlist'}
        aria-pressed={liked}
      >
        {liked ? '♥' : '♡'}
      </button>
      <Link to={`/product/${product.id}`} className="pc-media">
        <ProductImage product={product} />
        {product.discountPercent > 0 && <span className="badge-off">{product.discountPercent}% off</span>}
      </Link>
      <div className="pc-body">
        <span className="pc-brand">{product.brand}</span>
        <Link to={`/product/${product.id}`} className="pc-title">
          {product.name}
        </Link>
        {product.ratingCount > 0 ? <Stars value={product.rating} count={product.ratingCount} /> : <span className="muted small">No ratings yet</span>}
        <div className="price-row">
          <strong className="price">{money(product.price)}</strong>
          {product.mrp > product.price && <s className="mrp">{money(product.mrp)}</s>}
        </div>
        {soldOut ? (
          <span className="stock-out">Out of stock</span>
        ) : product.stock <= 5 ? (
          <span className="stock-low">Only {product.stock} left</span>
        ) : null}
        <button className="btn btn-accent btn-block" disabled={soldOut || qtyOf(product.id) >= product.stock} onClick={() => add(product, 1)}>
          {soldOut ? 'Sold out' : 'Add to cart'}
        </button>
      </div>
    </article>
  )
}

export function ProductSkeletons({ n = 8 }) {
  return Array.from({ length: n }, (_, i) => (
    <div className="card product-card skeleton-card" key={i} aria-hidden="true">
      <div className="sk sk-img" />
      <div className="pc-body">
        <div className="sk sk-line short" />
        <div className="sk sk-line" />
        <div className="sk sk-line short" />
      </div>
    </div>
  ))
}
