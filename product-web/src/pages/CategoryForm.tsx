// src/pages/CategoryForm.tsx
import { useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createCategory, getCategory, updateCategory } from '../services/categories'
import { useNavigate, useParams } from 'react-router-dom'

const schema = z.object({ name: z.string().min(2, 'Informe pelo menos 2 caracteres') })
type FormData = z.infer<typeof schema>

export default function CategoryForm() {
  const { id } = useParams()
  const editing = Boolean(id)
  const navigate = useNavigate()
  const qc = useQueryClient()

  const { data } = useQuery({
    queryKey: ['category', id],
    queryFn: () => getCategory(Number(id)),
    enabled: editing,
  })

  const { register, handleSubmit, formState: { errors }, reset } = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: { name: '' }, 
  })

  useEffect(() => {
    if (editing && data) {
      reset({ name: data.name })
    }
  }, [editing, data, reset])

  const mutation = useMutation({
    mutationFn: (form: FormData) =>
      editing ? updateCategory(Number(id), form) : createCategory(form),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['categories'] })
      navigate('/categories')
    },
  })

  return (
    <form className="max-w-xl space-y-3" onSubmit={handleSubmit(form => mutation.mutate(form))}>
      <h2 className="text-lg font-semibold">{editing ? 'Editar' : 'Nova'} Categoria</h2>

      <div>
        <label className="block text-sm">Nome</label>
        <input className="border rounded px-2 py-1 w-full" {...register('name')} />
        <span className="text-red-600 text-sm">{errors.name?.message}</span>
      </div>

      <div className="flex gap-2">
        <button disabled={mutation.isPending} className="px-3 py-2 border rounded bg-black text-white">
          {editing ? 'Salvar' : 'Criar'}
        </button>
        <button type="button" onClick={() => navigate(-1)} className="px-3 py-2 border rounded">
          Cancelar
        </button>
      </div>
    </form>
  )
}
