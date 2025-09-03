type Props = {
    page: number; totalPages: number;
    onChange: (page: number) => void;
  }
  export default function Pagination({ page, totalPages, onChange }: Props) {
    if (totalPages <= 1) return null
    const prev = () => onChange(Math.max(0, page - 1))
    const next = () => onChange(Math.min(totalPages - 1, page + 1))
    return (
      <div className="flex items-center gap-2">
        <button className="px-3 py-1 border rounded" onClick={prev} disabled={page === 0}>Anterior</button>
        <span className="text-sm">Página {page + 1} de {totalPages}</span>
        <button className="px-3 py-1 border rounded" onClick={next} disabled={page + 1 >= totalPages}>Próxima</button>
      </div>
    )
  }
  