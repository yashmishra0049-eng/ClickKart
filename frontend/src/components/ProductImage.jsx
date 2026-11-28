import { useState } from 'react'
import { emojiFor } from '../utils/format'

export default function ProductImage({ product, className = '' }) {
  const [failed, setFailed] = useState(false)
  if (!product.imageUrl || failed) {
    return (
      <div className={`img-fallback ${className}`} role="img" aria-label={product.name}>
        <span>{emojiFor(product.category)}</span>
      </div>
    )
  }
  return (
    <img
      className={className}
      src={product.imageUrl}
      alt={product.name}
      loading="lazy"
      onError={() => setFailed(true)}
    />
  )
}
