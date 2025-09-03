
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { listCategories, deleteCategory } from '../services/categories'
import Pagination from '../components/Pagination'
import { Link } from 'react-router-dom'
import type {
  Page,
  CategoryResponseDTO,
} from "../types/api";


export default function CategoriesPage() {
  const qc = useQueryClient()
  const [q, setQ] = useState('')
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['categories', { q, page }],
    queryFn: (): Promise<Page<CategoryResponseDTO>> =>
      listCategories(q || undefined, { page, size: 10, sort: 'name,asc' }),
    placeholderData: (prev) => prev,
  })

  const onDelete = async (id: number) => {
    if (!confirm('Excluir categoria? Produtos vinculados impedem exclusão.')) return
    await deleteCategory(id)
    qc.invalidateQueries({ queryKey: ['categories'] })
  }

  return (
    <section className="space-y-4">
      <div className="flex items-end gap-2">
        <div>
          <label className="block text-sm">Busca</label>
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            className="border rounded px-2 py-1 w-64"
          />
        </div>
        <button className="px-3 py-2 border rounded" onClick={() => setPage(0)}>
          Buscar
        </button>
        <Link to="/categories/new" className="ml-auto px-3 py-2 border rounded bg-black text-white">
          Nova
        </Link>
      </div>

      {isLoading && <div>Carregando…</div>}

      {data && (
        <>
          <table className="w-full bg-white border">
            <thead className="bg-gray-100 text-left">
              <tr>
                <th className="p-2 border">Nome</th>
                <th className="p-2 border w-40">Ações</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((c) => (
                <tr key={c.id} className="border-t">
                  <td className="p-2 border">{c.name}</td>
                  <td className="p-2 border">
                    <div className="flex gap-2">
                      <Link className="px-2 py-1 border rounded" to={`/categories/${c.id}`}>
                        Editar
                      </Link>
                      <button className="px-2 py-1 border rounded" onClick={() => onDelete(c.id)}>
                        Excluir
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {data.content.length === 0 && (
                <tr>
                  <td className="p-2" colSpan={2}>
                    Nenhuma categoria.
                  </td>
                </tr>
              )}
            </tbody>
          </table>

          <div className="mt-3">
            <Pagination page={data.number} totalPages={data.totalPages} onChange={setPage} />
          </div>
        </>
      )}
    </section>
  )
}
