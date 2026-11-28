import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { productApi } from '../api'
import ProductCard, { ProductSkeletons } from '../components/ProductCard.jsx'
import Pagination from '../components/Pagination.jsx'
import useTitle from '../utils/useTitle'

const SORTS = [
  ['featured', 'Featured'],
  ['newest', 'Newest'],
  ['price_asc', 'Price: low to high'],
  ['price_desc', 'Price: high to low'],
  ['rating', 'Customer rating'],
  ['discount', 'Biggest discount'],
]
const PAGE_SIZE = 12

function Filters({ params, set, categories, brands, onClose }) {
  const [min, setMin] = useState(params.get('minPrice') || '')
  const [max, setMax] = useState(params.get('maxPrice') || '')
  const cat = params.get('category') || ''
  return (
    <aside className="filters card" aria-label="Filters">
      <div className="filters-head">
        <h3>Filters</h3>
        <button className="btn btn-ghost filters-close" onClick={onClose}>Done</button>
      </div>
      <fieldset>
        <legend>Category</legend>
        <label><input type="radio" name="cat" checked={!cat} onChange={() => set({ category: '', brand: '' })} /> All</label>
        {categories.map((c) => (
          <label key={c.name}>
            <input type="radio" name="cat" checked={cat === c.name} onChange={() => set({ category: c.name, brand: '' })} /> {c.name} <span className="muted">({c.count})</span>
          </label>
        ))}
      </fieldset>
      {brands.length > 0 && (
        <fieldset>
          <legend>Brand</legend>
          <label><input type="radio" name="brand" checked={!params.get('brand')} onChange={() => set({ brand: '' })} /> Any</label>
          {brands.map((b) => (
            <label key={b}><input type="radio" name="brand" checked={params.get('brand') === b} onChange={() => set({ brand: b })} /> {b}</label>
          ))}
        </fieldset>
      )}
      <fieldset>
        <legend>Price (₹)</legend>
        <form className="price-range" onSubmit={(e) => { e.preventDefault(); set({ minPrice: min, maxPrice: max }) }}>
          <input type="number" min="0" placeholder="Min" aria-label="Minimum price" value={min} onChange={(e) => setMin(e.target.value)} />
          <span>–</span>
          <input type="number" min="0" placeholder="Max" aria-label="Maximum price" value={max} onChange={(e) => setMax(e.target.value)} />
          <button className="btn btn-primary" type="submit">Go</button>
        </form>
      </fieldset>
      <fieldset>
        <legend>Customer rating</legend>
        {[4, 3, 2].map((r) => (
          <label key={r}><input type="radio" name="rating" checked={params.get('minRating') === String(r)} onChange={() => set({ minRating: r })} /> {r}★ &amp; up</label>
        ))}
        <label><input type="radio" name="rating" checked={!params.get('minRating')} onChange={() => set({ minRating: '' })} /> Any</label>
      </fieldset>
      <label className="check">
        <input type="checkbox" checked={params.get('inStock') === 'true'} onChange={(e) => set({ inStock: e.target.checked ? 'true' : '' })} /> In stock only
      </label>
      <button className="btn btn-ghost btn-block" onClick={() => { set({ category: '', brand: '', minPrice: '', maxPrice: '', minRating: '', inStock: '' }); setMin(''); setMax('') }}>
        Clear all
      </button>
    </aside>
  )
}

export default function Products() {
  const [params, setParams] = useSearchParams()
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [categories, setCategories] = useState([])
  const [brands, setBrands] = useState([])
  const [drawer, setDrawer] = useState(false)

  const q = params.get('q') || ''
  const category = params.get('category') || ''
  const sort = params.get('sort') || 'featured'
  useTitle(q ? `Search: ${q}` : category || 'All products')

  const set = (changes) => {
    const next = new URLSearchParams(params)
    Object.entries(changes).forEach(([k, v]) => (v === '' || v === null ? next.delete(k) : next.set(k, v)))
    if (!('page' in changes)) next.delete('page')
    setParams(next)
  }

  useEffect(() => {
    productApi.categories().then(setCategories).catch(() => {})
  }, [])
  useEffect(() => {
    productApi.brands(category).then(setBrands).catch(() => setBrands([]))
  }, [category])

  const query = params.toString()
  useEffect(() => {
    let cancelled = false
    setData(null)
    setError('')
    const p = Object.fromEntries(new URLSearchParams(query))
    productApi
      .list({ ...p, size: PAGE_SIZE })
      .then((d) => !cancelled && setData(d))
      .catch((e) => !cancelled && setError(e.message))
    return () => {
      cancelled = true
    }
  }, [query])

  return (
    <div className={`catalog ${drawer ? 'drawer-open' : ''}`}>
      <Filters params={params} set={set} categories={categories} brands={brands} onClose={() => setDrawer(false)} />
      <section>
        <div className="toolbar">
          <div>
            <h1 className="h-sm">{q ? `Results for “${q}”` : category || 'All products'}</h1>
            {data && <span className="muted small">{data.totalElements} products</span>}
          </div>
          <div className="toolbar-right">
            <button className="btn btn-ghost filters-toggle" onClick={() => setDrawer(true)}>☰ Filters</button>
            <label className="sort">
              <span className="visually-hidden">Sort by</span>
              <select value={sort} onChange={(e) => set({ sort: e.target.value })}>
                {SORTS.map(([v, l]) => <option key={v} value={v}>{l}</option>)}
              </select>
            </label>
          </div>
        </div>
        {error ? (
          <div className="empty"><p>{error}</p></div>
        ) : !data ? (
          <div className="grid grid-4"><ProductSkeletons n={8} /></div>
        ) : data.content.length === 0 ? (
          <div className="empty">
            <div className="empty-emoji">🔎</div>
            <h3>No products found</h3>
            <p className="muted">Try different keywords or clear some filters.</p>
          </div>
        ) : (
          <>
            <div className="grid grid-4">{data.content.map((p) => <ProductCard key={p.id} product={p} />)}</div>
            <Pagination page={data.page} totalPages={data.totalPages} onChange={(p) => { set({ page: p }); window.scrollTo(0, 0) }} />
          </>
        )}
      </section>
      {drawer && <div className="scrim" onClick={() => setDrawer(false)} />}
    </div>
  )
}
