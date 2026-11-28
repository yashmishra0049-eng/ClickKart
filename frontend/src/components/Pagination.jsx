export default function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null
  const pages = new Set([0, totalPages - 1, page - 1, page, page + 1])
  const list = [...pages].filter((p) => p >= 0 && p < totalPages).sort((a, b) => a - b)
  return (
    <nav className="pagination" aria-label="Pagination">
      <button className="btn btn-ghost" disabled={page === 0} onClick={() => onChange(page - 1)}>
        ← Prev
      </button>
      {list.map((p, i) => (
        <span key={p} className="pg-item">
          {i > 0 && p - list[i - 1] > 1 && <span className="muted">…</span>}
          <button className={`btn ${p === page ? 'btn-primary' : 'btn-ghost'}`} aria-current={p === page ? 'page' : undefined} onClick={() => onChange(p)}>
            {p + 1}
          </button>
        </span>
      ))}
      <button className="btn btn-ghost" disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        Next →
      </button>
    </nav>
  )
}
