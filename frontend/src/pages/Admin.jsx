import { useCallback, useEffect, useState } from 'react'
import { adminApi, productApi } from '../api'
import Pagination from '../components/Pagination.jsx'
import { useToast } from '../context/ToastContext'
import { dateTime, money } from '../utils/format'
import useTitle from '../utils/useTitle'

const STATUSES = ['PLACED', 'SHIPPED', 'DELIVERED', 'CANCELLED']
const BLANK = { name: '', description: '', brand: '', category: '', price: '', mrp: '', stock: '', imageUrl: '' }

function ProductModal({ product, onClose, onSaved }) {
  const toast = useToast()
  const [form, setForm] = useState(product ? { ...BLANK, ...product, mrp: product.mrp ?? '' } : BLANK)
  const [errors, setErrors] = useState({})
  const [busy, setBusy] = useState(false)
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    const er = {}
    if (!form.name.trim()) er.name = 'Required'
    if (!form.category.trim()) er.category = 'Required'
    if (!(Number(form.price) > 0)) er.price = 'Must be greater than 0'
    if (form.stock === '' || Number(form.stock) < 0) er.stock = 'Must be 0 or more'
    setErrors(er)
    if (Object.keys(er).length) return
    const body = {
      name: form.name.trim(), description: form.description, brand: form.brand.trim(), category: form.category.trim(),
      price: Number(form.price), mrp: form.mrp === '' ? Number(form.price) : Number(form.mrp), stock: Number(form.stock), imageUrl: form.imageUrl.trim(),
    }
    setBusy(true)
    try {
      if (product) await productApi.update(product.id, body)
      else await productApi.create(body)
      toast.success('Product saved')
      onSaved()
    } catch (err) {
      setErrors(err.errors || {})
      toast.error(err.message)
    } finally {
      setBusy(false)
    }
  }
  const f = (k, label, type = 'text') => (
    <div className="field">
      <label htmlFor={`f-${k}`}>{label}</label>
      <input id={`f-${k}`} type={type} step={type === 'number' ? 'any' : undefined} value={form[k]} onChange={set(k)} />
      {errors[k] && <span className="err">{errors[k]}</span>}
    </div>
  )
  return (
    <div className="modal-wrap" role="dialog" aria-modal="true" aria-label={product ? 'Edit product' : 'Add product'}>
      <div className="scrim" onClick={onClose} />
      <form className="modal card pad" onSubmit={submit} noValidate>
        <h3>{product ? 'Edit product' : 'Add product'}</h3>
        {f('name', 'Name')}
        <div className="two">{f('brand', 'Brand')}{f('category', 'Category')}</div>
        <div className="two">{f('price', 'Price (₹)', 'number')}{f('mrp', 'MRP (₹, optional)', 'number')}</div>
        <div className="two">{f('stock', 'Stock', 'number')}{f('imageUrl', 'Image URL')}</div>
        <div className="field">
          <label htmlFor="f-desc">Description</label>
          <textarea id="f-desc" rows="3" value={form.description || ''} onChange={set('description')} />
        </div>
        <div className="modal-actions">
          <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" disabled={busy}>{busy ? 'Saving…' : 'Save'}</button>
        </div>
      </form>
    </div>
  )
}

function Products() {
  const toast = useToast()
  const [data, setData] = useState(null)
  const [page, setPage] = useState(0)
  const [editing, setEditing] = useState(undefined) // undefined=closed, null=new, obj=edit
  const load = useCallback(() => productApi.list({ page, size: 10, sort: 'newest' }).then(setData).catch((e) => toast.error(e.message)), [page, toast])
  useEffect(() => { load() }, [load])

  const del = async (p) => {
    if (!window.confirm(`Delete “${p.name}”?`)) return
    try { await productApi.remove(p.id); toast.success('Deleted'); load() } catch (e) { toast.error(e.message) }
  }
  return (
    <section className="card pad">
      <div className="section-head"><h2>Products</h2><button className="btn btn-primary" onClick={() => setEditing(null)}>+ Add product</button></div>
      <div className="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th /></tr></thead>
          <tbody>
            {data?.content.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td><td>{p.name}</td><td>{p.category}</td><td>{money(p.price)}</td>
                <td className={p.stock <= 5 ? 'stock-low' : ''}>{p.stock}</td>
                <td className="actions"><button className="link-btn" onClick={() => setEditing(p)}>Edit</button><button className="link-btn danger" onClick={() => del(p)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {data && <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />}
      {editing !== undefined && <ProductModal product={editing} onClose={() => setEditing(undefined)} onSaved={() => { setEditing(undefined); load() }} />}
    </section>
  )
}

function Orders() {
  const toast = useToast()
  const [orders, setOrders] = useState(null)
  const load = useCallback(() => adminApi.orders().then(setOrders).catch((e) => toast.error(e.message)), [toast])
  useEffect(() => { load() }, [load])
  const change = async (o, status) => {
    try { await adminApi.setStatus(o.id, status); toast.success(`Order #${o.id} → ${status}`); load() } catch (e) { toast.error(e.message) }
  }
  return (
    <section className="card pad">
      <h2>Orders</h2>
      <div className="table-wrap">
        <table>
          <thead><tr><th>#</th><th>Customer</th><th>Date</th><th>Total</th><th>Items</th><th>Status</th></tr></thead>
          <tbody>
            {orders?.map((o) => (
              <tr key={o.id}>
                <td>{o.id}</td>
                <td>{o.customerName}<br /><span className="muted small">{o.customerEmail}</span></td>
                <td>{dateTime(o.createdAt)}</td><td>{money(o.total)}</td><td>{o.items.reduce((s, i) => s + i.quantity, 0)}</td>
                <td>
                  <select value={o.status} aria-label={`Status of order ${o.id}`} onChange={(e) => change(o, e.target.value)}>
                    {STATUSES.map((s) => <option key={s}>{s}</option>)}
                  </select>
                </td>
              </tr>
            ))}
            {orders?.length === 0 && <tr><td colSpan="6" className="muted">No orders yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  )
}

export default function Admin() {
  useTitle('Admin')
  const [stats, setStats] = useState(null)
  const [tab, setTab] = useState('products')
  useEffect(() => { adminApi.stats().then(setStats).catch(() => {}) }, [tab])
  const cards = stats && [
    ['Products', stats.products, '📦'], ['Users', stats.users, '👥'], ['Orders', stats.orders, '🧾'],
    ['Revenue', money(stats.revenue), '💰'], ['Low stock', stats.lowStock, '⚠️'],
  ]
  return (
    <>
      <h1 className="h-sm">Admin dashboard</h1>
      <div className="stats">
        {cards?.map(([l, v, e]) => <div key={l} className="card stat"><span>{e}</span><strong>{v}</strong><span className="muted small">{l}</span></div>)}
      </div>
      <div className="tabs" role="tablist">
        {['products', 'orders'].map((t) => <button key={t} role="tab" aria-selected={tab === t} className={tab === t ? 'on' : ''} onClick={() => setTab(t)}>{t[0].toUpperCase() + t.slice(1)}</button>)}
      </div>
      {tab === 'products' ? <Products /> : <Orders />}
    </>
  )
}
