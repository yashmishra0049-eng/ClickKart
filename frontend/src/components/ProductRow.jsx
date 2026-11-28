import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { productApi } from '../api'
import ProductCard, { ProductSkeletons } from './ProductCard.jsx'

export default function ProductRow({ title, params, to }) {
  const [items, setItems] = useState(null)
  const [failed, setFailed] = useState(false)
  useEffect(() => {
    productApi
      .list({ ...params, size: 5, page: 0 })
      .then((p) => setItems(p.content))
      .catch(() => setFailed(true))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [JSON.stringify(params)])
  if (failed) return null
  return (
    <section className="section">
      <div className="section-head">
        <h2>{title}</h2>
        <Link to={to}>See all →</Link>
      </div>
      <div className="grid grid-5">{items ? items.map((p) => <ProductCard key={p.id} product={p} />) : <ProductSkeletons n={5} />}</div>
    </section>
  )
}
