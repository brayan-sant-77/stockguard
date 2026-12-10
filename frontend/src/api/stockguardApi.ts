import { apiRequest, buildQuery, normalizePage } from './client';
import type {
  CategoryRequest,
  CategoryResponse,
  MovementReportResponse,
  PageResponse,
  ProductRequest,
  ProductResponse,
  ProductUpdateRequest,
  StockAlertResponse,
  StockEntryRequest,
  StockExitRequest,
  StockMovementCorrectionRequest,
  StockMovementResponse,
  StockStatus,
  StockSummaryResponse,
  SupplierRequest,
  SupplierResponse,
  TypeOfMovement,
} from '../types/api';

export interface ProductFilterParams {
  name?: string;
  code?: string;
  categoryId?: number;
  supplierId?: number;
  minPrice?: number;
  maxPrice?: number;
  includeInactive?: boolean;
  page?: number;
  size?: number;
  sort?: string;
}

export interface MovementFilterParams {
  productId?: number;
  type?: TypeOfMovement;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}

export const categoriesApi = {
  list: () => apiRequest<CategoryResponse[]>('/categories'),
  getById: (id: number) => apiRequest<CategoryResponse>(`/categories/${id}`),
  create: (payload: CategoryRequest) =>
    apiRequest<CategoryResponse>('/categories', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  update: (id: number, payload: CategoryRequest) =>
    apiRequest<CategoryResponse>(`/categories/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  remove: (id: number) =>
    apiRequest<void>(`/categories/${id}`, {
      method: 'DELETE',
    }),
};

export const suppliersApi = {
  list: () => apiRequest<SupplierResponse[]>('/suppliers'),
  getById: (id: number) => apiRequest<SupplierResponse>(`/suppliers/${id}`),
  create: (payload: SupplierRequest) =>
    apiRequest<SupplierResponse>('/suppliers', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  update: (id: number, payload: SupplierRequest) =>
    apiRequest<SupplierResponse>(`/suppliers/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  remove: (id: number) =>
    apiRequest<void>(`/suppliers/${id}`, {
      method: 'DELETE',
    }),
};

export const productsApi = {
  list: async (params: ProductFilterParams = {}): Promise<PageResponse<ProductResponse>> => {
    const query = buildQuery({
      name: params.name,
      code: params.code,
      categoryId: params.categoryId,
      supplierId: params.supplierId,
      minPrice: params.minPrice,
      maxPrice: params.maxPrice,
      includeInactive: params.includeInactive ?? false,
      page: params.page ?? 0,
      size: params.size ?? 10,
      sort: params.sort ?? 'name,asc',
    });
    const raw = await apiRequest<Record<string, unknown>>(`/products${query}`);
    return normalizePage<ProductResponse>(raw);
  },
  getById: (id: number) => apiRequest<ProductResponse>(`/products/${id}`),
  getByCode: (code: string) => apiRequest<ProductResponse>(`/products/code/${encodeURIComponent(code)}`),
  create: (payload: ProductRequest) =>
    apiRequest<ProductResponse>('/products', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  update: (id: number, payload: ProductUpdateRequest) =>
    apiRequest<ProductResponse>(`/products/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    }),
  remove: (id: number) =>
    apiRequest<void>(`/products/${id}`, {
      method: 'DELETE',
    }),
};

export const stockApi = {
  listMovements: async (params: MovementFilterParams = {}): Promise<PageResponse<StockMovementResponse>> => {
    const query = buildQuery({
      productId: params.productId,
      type: params.type,
      startDate: params.startDate,
      endDate: params.endDate,
      page: params.page ?? 0,
      size: params.size ?? 15,
    });
    const raw = await apiRequest<Record<string, unknown>>(`/stock/movements${query}`);
    return normalizePage<StockMovementResponse>(raw);
  },
  listByProduct: async (productId: number, page = 0, size = 15): Promise<PageResponse<StockMovementResponse>> => {
    const query = buildQuery({ page, size });
    const raw = await apiRequest<Record<string, unknown>>(`/stock/products/${productId}/movements${query}`);
    return normalizePage<StockMovementResponse>(raw);
  },
  registerEntry: (payload: StockEntryRequest) =>
    apiRequest<StockMovementResponse>('/stock/entries', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  registerExit: (payload: StockExitRequest) =>
    apiRequest<StockMovementResponse>('/stock/exits', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  reverseMovement: (id: number, payload: StockMovementCorrectionRequest) =>
    apiRequest<StockMovementResponse>(`/stock/movements/${id}/reverse`, {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};

export const reportsApi = {
  getStockAlerts: (status?: StockStatus) => {
    const query = buildQuery({ status });
    return apiRequest<StockAlertResponse[]>(`/reports/stock-alerts${query}`);
  },
  getStockSummary: () => apiRequest<StockSummaryResponse>('/reports/stock-summary'),
  getMovementReport: (params: { startDate?: string; endDate?: string; topLimit?: number } = {}) => {
    const query = buildQuery({
      startDate: params.startDate,
      endDate: params.endDate,
      topLimit: params.topLimit ?? 10,
    });
    return apiRequest<MovementReportResponse>(`/reports/movements${query}`);
  },
};
