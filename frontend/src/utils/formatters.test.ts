import { describe, expect, it } from 'vitest';
import { formatCurrency, formatDateTime } from './formatters';

describe('formatters', () => {
  it('formats currency in Brazilian real', () => {
    expect(formatCurrency(24.5)).toContain('24');
  });

  it('formats an ISO date as a readable date', () => {
    const formatted = formatDateTime('2026-12-09T11:17:51');
    expect(formatted).toMatch(/\d{2}\/\d{2}\/\d{2}/);
  });
});
