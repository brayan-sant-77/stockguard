export type StockStatus = 'NORMAL' | 'LOW_STOCK' | 'OUT_OF_STOCK';
export type TypeOfMovement = 'ENTRY' | 'EXIT';

export interface FieldErrorDetail {
  field: string;
  message: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  errorCode: string;
  message: string;
  path: string;
  fieldErrors?: FieldErrorDetail[];
}

export interface CategoryRequest {
  name: string;
  description?: string | null;
}

export interface CategoryResponse {
  id: number;
  name: string;
  description: string | null;
}

export interface SupplierRequest {
  companyName: string;
  cnpj: string;
  email: string;
  phone?: string | null;
}

export interface SupplierResponse {
  id: number;
  companyName: string;
  cnpj: string;
  email: string;
  phone: string | null;
}

export interface ProductRequest {
  name: string;
  description?: string | null;
  code: string;
  price: number;
  stockQuantity: number;
  minimumStock: number;
  categoryId: number;
  supplierIds: number[];
}

export interface ProductUpdateRequest {
  name: string;
  description?: string | null;
  price: number;
  minimumStock: number;
  categoryId: number;
  supplierIds: number[];
}

export interface ProductResponse {
  id: number;
  name: string;
  description: string | null;
  code: string;
  price: number;
  stockQuantity: number;
  minimumStock: number;
  stockStatus: StockStatus;
  active: boolean;
  deletedAt: string | null;
  category: CategoryResponse;
  suppliers: SupplierResponse[];
}

export interface StockEntryRequest {
  productId: number;
  quantity: number;
  observation?: string | null;
}

export interface StockExitRequest {
  productId: number;
  quantity: number;
  observation?: string | null;
}

export interface StockMovementCorrectionRequest {
  reason: string;
}

export interface StockMovementResponse {
  id: number;
  productId: number;
  productName: string;
  productCode: string;
  type: TypeOfMovement;
  quantity: number;
  dateTime: string;
  observation: string | null;
  reversed: boolean;
  correctedMovementId: number | null;
}

export interface StockAlertResponse {
  productId: number;
  productName: string;
  productCode: string;
  categoryName: string;
  stockQuantity: number;
  minimumStock: number;
  status: StockStatus;
}

export interface CategoryProductCountResponse {
  categoryId: number;
  categoryName: string;
  productCount: number;
}

export interface StockSummaryResponse {
  totalProducts: number;
  lowStockProductsCount: number;
  outOfStockProductsCount: number;
  productsByCategory: CategoryProductCountResponse[];
}

export interface ProductMovementVolumeResponse {
  productId: number;
  productName: string;
  productCode: string;
  movementsCount: number;
  totalQuantityMoved: number;
}

export interface MovementReportResponse {
  startDate: string;
  endDate: string;
  totalEntriesQuantity: number;
  totalExitsQuantity: number;
  entriesCount: number;
  exitsCount: number;
  topMovedProducts: ProductMovementVolumeResponse[];
}

export interface PageResponse<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
