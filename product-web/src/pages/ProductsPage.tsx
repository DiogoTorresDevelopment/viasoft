import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { listProducts, deleteProduct } from '../services/products'
import Pagination from '../components/Pagination'
import ErrorAlert from '../components/ErrorAlert'
import type { ProblemDetail, Page } from '../types/api'
import type { ProductResponseDTO } from '../types/api'
import { Link } from 'react-router-dom'

export default function ProductsPage() {
  const qc = useQueryClient()
  const [q, setQ] = useState('')
  const [categoryId, setCategoryId] = useState<number | undefined>(undefined)
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [page, setPage] = useState(0)

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['products', { q, categoryId, minPrice, maxPrice, page }],
    queryFn: (): Promise<Page<ProductResponseDTO>> =>
      listProducts(
        {
          q: q || undefined,
          categoryId,
          minPrice: minPrice || undefined,
          maxPrice: maxPrice || undefined,
        },
        { page, size: 10, sort: 'name,asc' }
      ),
    placeholderData: (prev) => prev,
  })

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const problem = (error as any)?.response?.data as ProblemDetail | undefined

  const onDelete = async (id: number) => {
    if (!confirm('Excluir produto?')) return
    await deleteProduct(id)
    qc.invalidateQueries({ queryKey: ['products'] })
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
        <div>
          <label className="block text-sm">Categoria ID</label>
          <input
            value={categoryId ?? ''}
            onChange={(e) =>
              setCategoryId(e.target.value ? Number(e.target.value) : undefined)
            }
            className="border rounded px-2 py-1 w-32"
          />
        </div>
        <div>
          <label className="block text-sm">Preço mín</label>
          <input
            value={minPrice}
            onChange={(e) => setMinPrice(e.target.value)}
            className="border rounded px-2 py-1 w-28"
          />
        </div>
        <div>
          <label className="block text-sm">Preço máx</label>
          <input
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)}
            className="border rounded px-2 py-1 w-28"
          />
        </div>
        <button className="px-3 py-2 border rounded" onClick={() => setPage(0)}>
          Buscar
        </button>
        <Link
          to="/products/new"
          className="ml-auto px-3 py-2 border rounded bg-black text-white"
        >
          Novo
        </Link>
      </div>

      {isError && problem && <ErrorAlert problem={problem} />}
      {isLoading && <div>Carregando…</div>}

      {data && (
        <>
          <table className="w-full bg-white border">
            <thead className="bg-gray-100 text-left">
              <tr>
                <th className="p-2 border">Nome</th>
                <th className="p-2 border">SKU</th>
                <th className="p-2 border">Preço</th>
                <th className="p-2 border">Estoque</th>
                <th className="p-2 border">Categoria</th>
                <th className="p-2 border w-40">Ações</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((p) => (
                <tr key={p.id} className="border-t">
                  <td className="p-2 border">{p.name}</td>
                  <td className="p-2 border">{p.sku}</td>
                  <td className="p-2 border">{p.price}</td>
                  <td className="p-2 border">{p.stock}</td>
                  <td className="p-2 border">{p.categoryName ?? '-'}</td>
                  <td className="p-2 border">
                    <div className="flex gap-2">
                      <Link className="px-2 py-1 border rounded" to={`/products/${p.id}`}>
                        Editar
                      </Link>
                      <button
                        className="px-2 py-1 border rounded"
                        onClick={() => onDelete(p.id)}
                      >
                        Excluir
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {data.content.length === 0 && (
                <tr>
                  <td className="p-2" colSpan={6}>
                    Nenhum produto.
                  </td>
                </tr>
              )}
            </tbody>
          </table>

          <div className="mt-3">
            <Pagination
              page={data.number}
              totalPages={data.totalPages}
              onChange={setPage}
            />
          </div>
        </>
      )}
    </section>
  )
}
