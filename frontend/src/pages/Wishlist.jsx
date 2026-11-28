import { Link } from 'react-router-dom'
import ProductCard from '../components/ProductCard.jsx'
import { useWishlist } from '../context/WishlistContext'
import useTitle from '../utils/useTitle'

export default function Wishlist() {
  useTitle('Wishlist')
  const { items } = useWishlist()
  if (items.length === 0)
    return (
      <div className="empty">
        <div className="empty-emoji">💝</div>
        <h2>Your wishlist is empty</h2>
        <p className="muted">Tap the heart on any product to save it for later.</p>
        <Link to="/products" className="btn btn-primary">Discover products</Link>
      </div>
    )
  return (
    <>
      <h1 className="h-sm">My wishlist <span className="muted small">({items.length})</span></h1>
      <div className="grid grid-4">{items.map((p) => <ProductCard key={p.id} product={p} />)}</div>
    </>
  )
}
