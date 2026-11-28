import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { orderApi } from '../api'
import ProductImage from '../components/ProductImage.jsx'
import Spinner from '../components/Spinner.jsx'
import { useToast } from '../context/ToastContext'
import { dateTime, money } from '../utils/format'
import useTitle from '../utils/useTitle'

const STEPS = ['PLACED', 'SHIPPED', 'DELIVERED']

export function Status({ status }) {
  return <span className={`status status-${status.toLowerCase()}`}>{status}</span>
}

export function Tracker({ status }) {
  if (status === 'CANCELLED') return <p className="stock-out">This order was cancelled.</p>
  const at = STEPS.indexOf(status)
  return (
    <ol className="tracker" aria-label="Order progress">
      {STEPS.map((s, i) => (
        <li key={s} className={i <= at ? 'done' : ''}><span>{i <= at ? '✓' : i + 1}</span>{s.charAt(0) + s.slice(1).toLowerCase()}</li>
      ))}
    </ol>
  )
}

export default function Orders() {
  useTitle('My orders')
  const toast = useToast()
  const [orders, setOrders] = useState(null)
  const [open, setOpen] = useState(null)
  const load = useCallback(() => orderApi.list().then(setOrders).catch((e) => { toast.error(e.message); setOrders([]) }), [toast])
  useEffect(() => { load() }, [load])

  const cancel = async (o) => {
    if (!window.confirm(`Cancel order #${o.id}?`)) return
    try {
      await orderApi.cancel(o.id)
      toast.success('Order cancelled')
      load()
    } catch (e) {
      toast.error(e.message)
    }
  }

  if (!orders) return <Spinner />
  if (orders.length === 0)
    return (
      <div className="empty">
        <div className="empty-emoji">📦</div>
        <h2>No orders yet</h2>
        <Link to="/products" className="btn btn-primary">Start shopping</Link>
      </div>
    )
  return (
    <>
      <h1 className="h-sm">My orders</h1>
      <ul className="stack">
        {orders.map((o) => (
          <li key={o.id} className="card pad order">
            <div className="order-head">
              <div><strong>Order #{o.id}</strong><br /><span className="muted small">{dateTime(o.createdAt)}</span></div>
              <div><span className="muted small">Total</span><br /><strong>{money(o.total)}</strong></div>
              <Status status={o.status} />
              <button className="btn btn-ghost" onClick={() => setOpen(open === o.id ? null : o.id)} aria-expanded={open === o.id}>
                {open === o.id ? 'Hide details' : 'View details'}
              </button>
            </div>
            <Tracker status={o.status} />
            {open === o.id && (
              <div className="order-body">
                <ul className="mini-list">
                  {o.items.map((i) => (
                    <li key={i.productId}>
                      <div className="mini-img"><ProductImage product={{ name: i.productName, imageUrl: i.imageUrl, category: '' }} /></div>
                      <Link to={`/product/${i.productId}`}>{i.productName} × {i.quantity}</Link>
                      <strong>{money(i.lineTotal)}</strong>
                    </li>
                  ))}
                </ul>
                <p className="small">Subtotal {money(o.subtotal)} · Shipping {o.shippingFee ? money(o.shippingFee) : 'FREE'} · Paid via {o.paymentMethod}</p>
                <p className="small muted">Ship to {o.shippingName}, {o.phone} — {o.address}</p>
                {o.status === 'PLACED' && <button className="btn btn-danger" onClick={() => cancel(o)}>Cancel order</button>}
              </div>
            )}
          </li>
        ))}
      </ul>
    </>
  )
}
