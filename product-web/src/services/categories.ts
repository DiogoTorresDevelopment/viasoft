
import api from "../lib/api";
import type {
  Page,
  Pageable,
  CategoryCreateDTO,
  CategoryUpdateDTO,
  CategoryResponseDTO,
} from "../types/api";

export async function listCategories(
  q?: string,
  pageable: Pageable = { page: 0, size: 10, sort: "name,asc" }
): Promise<Page<CategoryResponseDTO>> {
  const params: Record<string, unknown> = { ...pageable };
  if (q) params.q = q;
  const { data } = await api.get<Page<CategoryResponseDTO>>("/api/categories", {
    params,
  });
  return data;
}

export async function createCategory(
  body: CategoryCreateDTO
): Promise<CategoryResponseDTO> {
  const { data } = await api.post<CategoryResponseDTO>("/api/categories", body);
  return data;
}

export async function getCategory(id: number): Promise<CategoryResponseDTO> {
  const { data } = await api.get<CategoryResponseDTO>(`/api/categories/${id}`);
  return data;
}

export async function updateCategory(
  id: number,
  body: CategoryUpdateDTO
): Promise<CategoryResponseDTO> {
  const { data } = await api.put<CategoryResponseDTO>(
    `/api/categories/${id}`,
    body
  );
  return data;
}

export async function deleteCategory(id: number): Promise<void> {
  await api.delete(`/api/categories/${id}`);
}

