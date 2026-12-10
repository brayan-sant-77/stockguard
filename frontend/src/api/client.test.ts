import { describe, expect, it } from 'vitest';
import { buildQuery, normalizePage } from './client';

describe('client helpers', () => {
  it('builds query params without empty values', () => {
    expect(buildQuery({ name: 'Arroz', page: 0, categoryId: null })).toBe('?name=Arroz&page=0');
  });

  it('normalizes Spring page metadata', () => {
    expect(normalizePage({ content: [{ id: 1 }], page: { number: 2, size: 10, totalElements: 21, totalPages: 3 } }))
      .toEqual({ content: [{ id: 1 }], number: 2, size: 10, totalElements: 21, totalPages: 3 });
  });
});
