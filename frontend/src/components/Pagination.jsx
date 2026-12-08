export default function Pagination({ page, size, total, onChange }) {
  const totalPaginas = Math.max(1, Math.ceil(total / size))

  return (
    <nav className="pagination" aria-label="Paginação">
      <button disabled={page === 0} onClick={() => onChange(page - 1)}>Anterior</button>
      <span>Página {page + 1} de {totalPaginas}</span>
      <button disabled={page + 1 >= totalPaginas} onClick={() => onChange(page + 1)}>Próxima</button>
    </nav>
  )
}
