import type { ApiErrorResponse, PageResponse } from '../types/api';

const BASE_URL = (import.meta.env.VITE_API_URL as string | undefined)?.replace(/\/$/, '') ?? '/api';
let basicAuthHeader: string | undefined;

export function setApiCredentials(username: string, password: string): void {
  const credentials = new TextEncoder().encode(`${username}:${password}`);
  basicAuthHeader = `Basic ${btoa(String.fromCharCode(...credentials))}`;
}

export function clearApiCredentials(): void {
  basicAuthHeader = undefined;
}

export class ApiClientError extends Error {
  status: number;
  errorCode: string;
  fieldErrors: Record<string, string>;

  constructor(message: string, status: number, errorCode = 'UNKNOWN_ERROR', fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiClientError';
    this.status = status;
    this.errorCode = errorCode;
    this.fieldErrors = fieldErrors;
  }
}

export function buildQuery(params: Record<string, string | number | boolean | undefined | null>): string {
  const searchParams = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      searchParams.set(key, String(value));
    }
  });
  const query = searchParams.toString();
  return query ? `?${query}` : '';
}

export async function apiRequest<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
      ...(basicAuthHeader ? { Authorization: basicAuthHeader } : {}),
    },
  });

  if (!response.ok) {
    let parsedError: ApiErrorResponse | null = null;
    try {
      parsedError = (await response.json()) as ApiErrorResponse;
    } catch {
      parsedError = null;
    }

    const fieldErrors: Record<string, string> = {};
    parsedError?.fieldErrors?.forEach((detail) => {
      if (!fieldErrors[detail.field]) {
        fieldErrors[detail.field] = detail.message;
      }
    });

    throw new ApiClientError(
      parsedError?.message || `Erro na requisição (${response.status})`,
      response.status,
      parsedError?.errorCode || 'HTTP_ERROR',
      fieldErrors,
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

interface SpringRawPage<T> {
  content?: T[];
  number?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
  page?: {
    number?: number;
    size?: number;
    totalElements?: number;
    totalPages?: number;
  };
}

export function normalizePage<T>(raw: SpringRawPage<T>): PageResponse<T> {
  const pageMeta = raw.page ?? raw;
  return {
    content: raw.content ?? [],
    number: pageMeta.number ?? 0,
    size: pageMeta.size ?? 20,
    totalElements: pageMeta.totalElements ?? 0,
    totalPages: pageMeta.totalPages ?? 0,
  };
}
