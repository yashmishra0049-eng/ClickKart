import { Link } from 'react-router-dom'
import ProductImage from '../components/ProductImage.jsx'
import QtyStepper from '../components/QtyStepper.jsx'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { FREE_SHIPPING_AT, money } from '../utils/format'
import useTitle from '../utils/useTitle'

export function Summary({ cart, children }) {
  const missing = FREE_SHIPPING_AT - cart.subtotal
  return (
    <aside className="card pad summary">
      <h3>Order summary</h3>
      <dl>
        <dt>Items ({cart.totalItems})</dt><dd>{money(cart.subtotal)}</dd>
        <dt>Shipping</dt><dd>{cart.shippingFee ? money(cart.shippingFee) : <span className="stock-ok">FREE</span>}</dd>
        <dt className="total">Total</dt><dd className="total">{money(cart.total)}</dd>
      </dl>
      {missing > 0 && cart.items.length > 0 && <p className="note">Add {money(missing)} more for free shipping.</p>}
      {children}
    </aside>
  )
}

export default function Cart() {
  useTitle('Your cart')
  const { cart, setQty, removeItem } = useCart()
  const { user } = useAuth()
  if (cart.items.length === 0)
    return (
      <div className="empty">
        <div className="empty-emoji">🛒</div>
        <h2>Your cart is empty</h2>
        <p className="muted">Looks like you haven’t added anything yet.</p>
        <Link to="/products" className="btn btn-primary">Start shopping</Link>
      </div>
    )
  return (
    <>
      <h1 className="h-sm">Shopping cart</h1>
      <div className="cart-layout">
        <ul className="cart-list">
          {cart.items.map(({ product, quantity, lineTotal }) => (
            <li key={product.id} className="card cart-item">
              <Link to={`/product/${product.id}`} className="ci-img"><ProductImage product={product} /></Link>
              <div className="ci-info">
                <Link to={`/product/${product.id}`} className="pc-title">{product.name}</Link>
                <span className="muted small">{product.brand}</span>
                {quantity >= product.stock && <span className="stock-low">Max available quantity</span>}
                <div className="ci-actions">
                  <QtyStepper value={quantity} max={product.stock} onChange={(n) => setQty(product, n)} />
                  <button className="link-btn" onClick={() => removeItem(product)}>Remove</button>
                </div>
              </div>
              <div className="ci-price">
                <strong>{money(lineTotal)}</strong>
                <span className="muted small">{money(product.price)} each</span>
              </div>
            </li>
          ))}
        </ul>
        <Summary cart={cart}>
          {user ? (
            <Link to="/checkout" className="btn btn-accent btn-block btn-lg">Proceed to checkout</Link>
          ) : (
            <>
              <Link to="/login" state={{ from: '/checkout' }} className="btn btn-accent btn-block btn-lg">Log in to checkout</Link>
              <p className="muted small">Your cart is saved and will be kept when you log in.</p>
            </>
          )}
        </Summary>
      </div>
    </>
  )
}
