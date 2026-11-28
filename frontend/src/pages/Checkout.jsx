import { useState } from 'react'
import { Link } from 'react-router-dom'
import { orderApi } from '../api'
import ProductImage from '../components/ProductImage.jsx'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { useToast } from '../context/ToastContext'
import { money } from '../utils/format'
import useTitle from '../utils/useTitle'
import { Summary } from './Cart.jsx'

const METHODS = [
  ['COD', 'Cash on delivery', 'Pay when your order arrives'],
  ['UPI', 'UPI', 'Simulated – no UPI ID needed'],
  ['CARD', 'Credit / debit card', 'Simulated – no card details needed'],
]

export default function Checkout() {
  useTitle('Checkout')
  const { user } = useAuth()
  const { cart, refresh } = useCart()
  const toast = useToast()
  const [form, setForm] = useState({ shippingName: user?.name || '', phone: '', address: '', paymentMethod: 'COD' })
  const [errors, setErrors] = useState({})
  const [busy, setBusy] = useState(false)
  const [placed, setPlaced] = useState(null)

  if (placed)
    return (
      <div className="empty success">
        <div className="empty-emoji">🎉</div>
        <h1>Order placed!</h1>
        <p>Your order <strong>#{placed.id}</strong> for {money(placed.total)} has been confirmed.</p>
        <div className="hero-cta center">
          <Link to="/orders" className="btn btn-primary">View my orders</Link>
          <Link to="/products" className="btn btn-ghost">Continue shopping</Link>
        </div>
      </div>
    )

  if (cart.items.length === 0)
    return (
      <div className="empty">
        <h2>Your cart is empty</h2>
        <Link to="/products" className="btn btn-primary">Browse products</Link>
      </div>
    )

  const set = (k, v) => setForm({ ...form, [k]: v })
  const submit = async (e) => {
    e.preventDefault()
    const er = {}
    if (form.shippingName.trim().length < 2) er.shippingName = 'Enter the recipient name'
    if (!/^\d{10}$/.test(form.phone)) er.phone = 'Enter a 10-digit mobile number'
    if (form.address.trim().length < 10) er.address = 'Enter a complete address (at least 10 characters)'
    setErrors(er)
    if (Object.keys(er).length) return
    setBusy(true)
    try {
      const order = await orderApi.place({ ...form, shippingName: form.shippingName.trim(), address: form.address.trim() })
      setPlaced(order)
      await refresh()
    } catch (err) {
      toast.error(err.message)
      setErrors(err.errors || {})
      refresh().catch(() => {})
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      <h1 className="h-sm">Checkout</h1>
      <form className="cart-layout" onSubmit={submit} noValidate>
        <div className="stack">
          <section className="card pad">
            <h3>1. Delivery address</h3>
            <div className="field">
              <label htmlFor="shippingName">Full name</label>
              <input id="shippingName" value={form.shippingName} onChange={(e) => set('shippingName', e.target.value)} autoComplete="name" />
              {errors.shippingName && <span className="err">{errors.shippingName}</span>}
            </div>
            <div className="field">
              <label htmlFor="phone">Mobile number</label>
              <input id="phone" inputMode="numeric" maxLength={10} value={form.phone} onChange={(e) => set('phone', e.target.value.replace(/\D/g, ''))} autoComplete="tel" />
              {errors.phone && <span className="err">{errors.phone}</span>}
            </div>
            <div className="field">
              <label htmlFor="address">Address</label>
              <textarea id="address" rows="3" value={form.address} onChange={(e) => set('address', e.target.value)} autoComplete="street-address" />
              {errors.address && <span className="err">{errors.address}</span>}
            </div>
          </section>
          <section className="card pad">
            <h3>2. Payment method</h3>
            <div className="methods">
              {METHODS.map(([v, l, d]) => (
                <label key={v} className={`method ${form.paymentMethod === v ? 'on' : ''}`}>
                  <input type="radio" name="pm" checked={form.paymentMethod === v} onChange={() => set('paymentMethod', v)} />
                  <span><strong>{l}</strong><br /><span className="muted small">{d}</span></span>
                </label>
              ))}
            </div>
            <p className="note">🔒 This is a demo store: payments are simulated and no card, UPI or bank details are collected.</p>
          </section>
          <section className="card pad">
            <h3>3. Review items</h3>
            <ul className="mini-list">
              {cart.items.map(({ product, quantity, lineTotal }) => (
                <li key={product.id}>
                  <div className="mini-img"><ProductImage product={product} /></div>
                  <span>{product.name} × {quantity}</span>
                  <strong>{money(lineTotal)}</strong>
                </li>
              ))}
            </ul>
          </section>
        </div>
        <Summary cart={cart}>
          <button className="btn btn-accent btn-block btn-lg" disabled={busy}>{busy ? 'Placing order…' : 'Place order'}</button>
        </Summary>
      </form>
    </>
  )
}
