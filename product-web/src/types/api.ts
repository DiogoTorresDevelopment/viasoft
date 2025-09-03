export type Pageable = {
    page?: number;   // zero-based
    size?: number;
    sort?: string;   // ex: 'name,asc'
  }
  
  export type Page<T> = {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number; // página atual (zero-based)
  }
  
  export type CategoryResponseDTO = {
    id: number;
    name: string;
    createdAt: string;
    updatedAt: string;
  }
  
  export type CategoryCreateDTO = { name: string }
  export type CategoryUpdateDTO = Partial<CategoryCreateDTO>
  
  export type ProductResponseDTO = {
    id: number;
    name: string;
    sku: string;
    price: string;  // BigDecimal vira string
    stock: number;
    categoryId?: number | null;
    categoryName?: string | null;
    createdAt: string;
    updatedAt: string;
  }
  
  export type ProductCreateDTO = {
    name: string;
    sku: string;
    price: string;  // enviar como string
    stock: number;
    categoryId: number;
  }
  
  export type ProductUpdateDTO = Partial<ProductCreateDTO>
  
  export type ProblemDetail = {
    type?: string;
    title?: string;
    status?: number;
    detail?: string;
    instance?: string;
    code?: string;
    timestamp?: string;
    path?: string;
    correlationId?: string;
    fields?: Record<string, string>;
  }
  