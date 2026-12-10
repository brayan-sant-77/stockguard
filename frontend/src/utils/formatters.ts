import type { StockStatus, TypeOfMovement } from '../types/api';

const currencyFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
});

const dateTimeFormatter = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
});

export function formatCurrency(value: number): string {
  return currencyFormatter.format(value);
}

export function formatDateTime(isoString: string | null | undefined): string {
  if (!isoString) {
    return '—';
  }
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) {
    return isoString;
  }
  return dateTimeFormatter.format(date);
}

export function formatCnpj(cnpj: string): string {
  const digits = cnpj.replace(/\D/g, '');
  if (digits.length !== 14) {
    return cnpj;
  }
  return digits.replace(/^(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})$/, '$1.$2.$3/$4-$5');
}

export function stockStatusLabel(status: StockStatus): string {
  switch (status) {
    case 'NORMAL':
      return 'Normal';
    case 'LOW_STOCK':
      return 'Estoque baixo';
    case 'OUT_OF_STOCK':
      return 'Sem estoque';
  }
}

export function movementTypeLabel(type: TypeOfMovement): string {
  return type === 'ENTRY' ? 'Entrada' : 'Saída';
}
