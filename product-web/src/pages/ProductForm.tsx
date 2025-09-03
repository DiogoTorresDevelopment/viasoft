import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { createProduct, getProduct, updateProduct } from '../services/products';
import { listCategories } from '../services/categories';
import { useNavigate, useParams } from 'react-router-dom';
import type { Page, CategoryResponseDTO } from '../types/api';
import type { Resolver } from 'react-hook-form';

const schema = z.object({
  name: z.string().min(2, 'Informe ao menos 2 caracteres'),
  sku: z.string().min(2, 'Informe ao menos 2 caracteres'),
  // aceita 123,45 ou 123.45 (2 casas)
  price: z.string().regex(/^\d+(?:[,.]\d{1,2})?$/, 'Use o formato 123,45'),
  stock: z.number().int().nonnegative('Estoque deve ser >= 0'),
  categoryId: z.number().int().positive('Selecione uma categoria'),
})
type FormData = z.infer<typeof schema>

export default function ProductForm() {
  const { id } = useParams()
  const editing = Boolean(id)
  const navigate = useNavigate()
  const qc = useQueryClient()

  const { data } = useQuery({
    queryKey: ['product', id],
    queryFn: () => getProduct(Number(id)),
    enabled: editing,
  })

  const { data: cats } = useQuery<Page<CategoryResponseDTO>>({
    queryKey: ['categories', { for: 'product-form' }],
    queryFn: () => listCategories(undefined, { page: 0, size: 1000, sort: 'name,asc' }),
  })
  const categories = cats?.content ?? []

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<FormData>({
    resolver: zodResolver(schema) as Resolver<FormData>, 
    defaultValues: { name: '', sku: '', price: '', stock: 0, categoryId: 0 },
  })

  useEffect(() => {
    if (editing && data) {
      reset({
        name: data.name,
        sku: data.sku,
        price: String(data.price ?? ''),
        stock: data.stock ?? 0,
        categoryId: data.categoryId ?? 0,
      })
    }
  }, [editing, data, reset])

  const mutation = useMutation({
    mutationFn: (form: FormData) => {
      const payload = { ...form, price: form.price.replace(',', '.') }
      return editing
        ? updateProduct(Number(id), payload)
        : createProduct(payload)
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['products'] })
      navigate('/')
    },
  })

  return (
    <form
      className="max-w-xl space-y-3"
      onSubmit={handleSubmit((form) => mutation.mutate(form))}
    >
      <h2 className="text-lg font-semibold">{editing ? 'Editar' : 'Novo'} Produto</h2>

      <div>
        <label className="block text-sm">Nome</label>
        <input className="border rounded px-2 py-1 w-full" {...register('name')} />
        <span className="text-red-600 text-sm">{errors.name?.message}</span>
      </div>

      <div>
        <label className="block text-sm">SKU</label>
        <input className="border rounded px-2 py-1 w-full" {...register('sku')} />
        <span className="text-red-600 text-sm">{errors.sku?.message}</span>
      </div>

      <div className="grid grid-cols-3 gap-3">
        <div>
          <label className="block text-sm">Preço</label>
          <input
            className="border rounded px-2 py-1 w-full"
            inputMode="decimal"
            pattern="\d+(?:[,.]\d{1,2})?"
            placeholder="123,45"
            {...register('price')}
          />
          <span className="text-red-600 text-sm">{errors.price?.message}</span>
        </div>

        <div>
          <label className="block text-sm">Estoque</label>
          <input
            className="border rounded px-2 py-1 w-full"
            type="number"
            min={0}
            step={1}
            {...register('stock', { valueAsNumber: true })}
          />
          <span className="text-red-600 text-sm">{errors.stock?.message}</span>
        </div>

        <div>
          <label className="block text-sm">Categoria</label>
          <select
            className="border rounded px-2 py-1 w-full"
            {...register('categoryId', { valueAsNumber: true })}
          >
            <option value={0}>Selecione...</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
          <span className="text-red-600 text-sm">{errors.categoryId?.message}</span>
        </div>
      </div>

      <div className="flex gap-2">
        <button
          disabled={mutation.isPending}
          className="px-3 py-2 border rounded bg-black text-white"
        >
          {editing ? 'Salvar' : 'Criar'}
        </button>
        <button
          type="button"
          onClick={() => history.back()}
          className="px-3 py-2 border rounded"
        >
          Cancelar
        </button>
      </div>
    </form>
  )
}
