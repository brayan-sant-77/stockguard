import type { StockStatus, TypeOfMovement } from '../types/api';
import { movementTypeLabel, stockStatusLabel } from '../utils/formatters';

export function StockStatusBadge({ status, active = true }: { status: StockStatus; active?: boolean }) {
  if (!active) {
    return <span className="badge badge-muted">Inativo</span>;
  }

  const variant =
    status === 'NORMAL'
      ? 'badge-success'
      : status === 'LOW_STOCK'
        ? 'badge-warning'
        : 'badge-danger';

  return <span className={`badge ${variant}`}>{stockStatusLabel(status)}</span>;
}

export function MovementTypeBadge({ type }: { type: TypeOfMovement }) {
  return (
    <span className={`badge ${type === 'ENTRY' ? 'badge-success' : 'badge-info'}`}>
      {movementTypeLabel(type)}
    </span>
  );
}
