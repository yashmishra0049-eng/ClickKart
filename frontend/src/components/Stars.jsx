export default function Stars({ value = 0, count, size = 14 }) {
  const pct = Math.max(0, Math.min(5, value)) * 20
  return (
    <span className="stars" title={`${value.toFixed?.(1) ?? value} out of 5`}>
      <span className="stars-bg" style={{ fontSize: size }} aria-hidden="true">
        ★★★★★
        <span className="stars-fg" style={{ width: `${pct}%` }}>
          ★★★★★
        </span>
      </span>
      <span className="visually-hidden">{value} out of 5 stars</span>
      {count !== undefined && <span className="stars-count">({count.toLocaleString('en-IN')})</span>}
    </span>
  )
}

export function StarInput({ value, onChange }) {
  return (
    <div className="star-input" role="radiogroup" aria-label="Rating">
      {[1, 2, 3, 4, 5].map((n) => (
        <button
          type="button"
          key={n}
          role="radio"
          aria-checked={value === n}
          aria-label={`${n} star${n > 1 ? 's' : ''}`}
          className={n <= value ? 'on' : ''}
          onClick={() => onChange(n)}
        >
          ★
        </button>
      ))}
    </div>
  )
}
