import api from "../lib/api";
import type {
  Page,
  Pageable,
  ProductCreateDTO,
  ProductUpdateDTO,
  ProductResponseDTO,
} from "../types/api";

export type ProductFilter = {
  q?: string;
  categoryId?: number;
  minPrice?: string;
  maxPrice?: string;
};

export async function listProducts(
  filter: ProductFilter,
  pageable: Pageable
): Promise<Page<ProductResponseDTO>> {
  const params: Record<string, unknown> = { ...pageable, ...filter };
  const { data } = await api.get<Page<ProductResponseDTO>>("/api/products", {
    params,
  });
  return data;
}

export async function createProduct(
  body: ProductCreateDTO
): Promise<ProductResponseDTO> {
  const { data } = await api.post<ProductResponseDTO>("/api/products", body);
  return data;
}

export async function getProduct(id: number): Promise<ProductResponseDTO> {
  const { data } = await api.get<ProductResponseDTO>(`/api/products/${id}`);
  return data;
}

export async function updateProduct(
  id: number,
  body: ProductUpdateDTO
): Promise<ProductResponseDTO> {
  const { data } = await api.put<ProductResponseDTO>(
    `/api/products/${id}`,
    body
  );
  return data;
}

export async function deleteProduct(id: number): Promise<void> {
  await api.delete(`/api/products/${id}`);
}
