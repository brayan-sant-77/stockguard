import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  ArrowDownCircle,
  ArrowUpCircle,
  ChevronLeft,
  ChevronRight,
  RotateCcw,
} from 'lucide-react';
import { ApiClientError } from '../api/client';
import { productsApi, stockApi } from '../api/stockguardApi';
import { Modal } from '../components/Modal';
import { MovementTypeBadge } from '../components/StatusBadge';
import { StockMovementModal } from '../components/StockMovementModal';
import type {
  PageResponse,
  ProductResponse,
  StockMovementResponse,
  TypeOfMovement,
} from '../types/api';
import { formatDateTime } from '../utils/formatters';

interface StockPageProps {
  onNotify: (type: 'success' | 'error', text: string) => void;
}

export function StockPage({ onNotify }: StockPageProps) {
  const [pageData, setPageData] = useState<PageResponse<StockMovementResponse>>({
    content: [],
    number: 0,
    size: 15,
    totalElements: 0,
    totalPages: 0,
  });
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [productFilter, setProductFilter] = useState('');
  const [typeFilter, setTypeFilter] = useState<TypeOfMovement | ''>('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [page, setPage] = useState(0);

  // Entry/Exit modal
  const [movementModal, setMovementModal] = useState<{ open: boolean; type: TypeOfMovement }>({
    open: false,
    type: 'ENTRY',
  });

  // Reversal modal
  const [reversingTarget, setReversingTarget] = useState<StockMovementResponse | null>(null);
  const [reason, setReason] = useState('');
  const [reversing, setReversing] = useState(false);
  const [reverseError, setReverseError] = useState<string | null>(null);

  const loadProducts = useCallback(async () => {
    try {
      const res = await productsApi.list({ page: 0, size: 100, includeInactive: true });
      setProducts(res.content);
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar produtos.');
    }
  }, [onNotify]);

  const loadMovements = useCallback(async () => {
    setLoading(true);
    try {
      const res = await stockApi.listMovements({
        productId: productFilter ? Number(productFilter) : undefined,
        type: typeFilter || undefined,
        startDate: startDate ? `${startDate}:00` : undefined,
        endDate: endDate ? `${endDate}:00` : undefined,
        page,
        size: 15,
      });
      setPageData(res);
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar movimentações.');
    } finally {
      setLoading(false);
    }
  }, [productFilter, typeFilter, startDate, endDate, page, onNotify]);

  useEffect(() => {
    void loadProducts();
  }, [loadProducts]);

  useEffect(() => {
    void loadMovements();
  }, [loadMovements]);

  function handleFilterSubmit(e: FormEvent) {
    e.preventDefault();
    setPage(0);
    void loadMovements();
  }

  function clearFilters() {
    setProductFilter('');
    setTypeFilter('');
    setStartDate('');
    setEndDate('');
    setPage(0);
  }

  async function handleReverse(e: FormEvent) {
    e.preventDefault();
    if (!reversingTarget) return;
    setReversing(true);
    setReverseError(null);

    try {
      await stockApi.reverseMovement(reversingTarget.id, { reason: reason.trim() });
      onNotify('success', `Movimentação #${reversingTarget.id} estornada com sucesso.`);
      setReversingTarget(null);
      setReason('');
      await Promise.all([loadMovements(), loadProducts()]);
    } catch (err) {
      if (err instanceof ApiClientError) {
        setReverseError(err.message);
      } else {
        setReverseError('Erro inesperado ao estornar movimentação.');
      }
    } finally {
      setReversing(false);
    }
  }

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Movimentações de Estoque</h1>
          <p className="page-subtitle">Registro de entradas, saídas e trilha completa de auditoria com estornos.</p>
        </div>
        <div className="row-actions">
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setMovementModal({ open: true, type: 'ENTRY' })}
          >
            <ArrowUpCircle size={16} />
            <span>Nova Entrada</span>
          </button>
          <button
            type="button"
            className="btn btn-dark"
            onClick={() => setMovementModal({ open: true, type: 'EXIT' })}
          >
            <ArrowDownCircle size={16} />
            <span>Nova Saída</span>
          </button>
        </div>
      </div>

      <section className="card">
        <form onSubmit={handleFilterSubmit} className="filter-panel">
          <div className="filter-grid filter-grid-4">
            <div className="form-field">
              <label htmlFor="m-prod">Produto</label>
              <select
                id="m-prod"
                value={productFilter}
                onChange={(e) => {
                  setProductFilter(e.target.value);
                  setPage(0);
                }}
              >
                <option value="">Todos</option>
                {products.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.code} — {p.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="m-type">Tipo</label>
              <select
                id="m-type"
                value={typeFilter}
                onChange={(e) => {
                  setTypeFilter(e.target.value as TypeOfMovement | '');
                  setPage(0);
                }}
              >
                <option value="">Todos</option>
                <option value="ENTRY">Entrada</option>
                <option value="EXIT">Saída</option>
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="m-start">Data Inicial</label>
              <input
                id="m-start"
                type="datetime-local"
                value={startDate}
                onChange={(e) => {
                  setStartDate(e.target.value);
                  setPage(0);
                }}
              />
            </div>

            <div className="form-field">
              <label htmlFor="m-end">Data Final</label>
              <input
                id="m-end"
                type="datetime-local"
                value={endDate}
                onChange={(e) => {
                  setEndDate(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>

          <div className="filter-footer">
            <span className="result-count">{pageData.totalElements} registro(s) de auditoria</span>
            <div className="row-actions">
              <button type="button" className="btn btn-secondary btn-sm" onClick={clearFilters}>
                Limpar filtros
              </button>
              <button type="submit" className="btn btn-dark btn-sm">
                Filtrar
              </button>
            </div>
          </div>
        </form>

        {loading ? (
          <div className="empty-state">Carregando movimentações...</div>
        ) : pageData.content.length === 0 ? (
          <div className="empty-state">Nenhuma movimentação encontrada.</div>
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Data / Hora</th>
                    <th>Produto</th>
                    <th>Tipo</th>
                    <th className="num">Quantidade</th>
                    <th>Observação</th>
                    <th>Auditoria</th>
                    <th className="actions-col">Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {pageData.content.map((mov) => {
                    const canReverse = !mov.reversed && mov.correctedMovementId === null;
                    return (
                      <tr key={mov.id} className={mov.reversed ? 'row-inactive' : ''}>
                        <td className="cell-code">#{mov.id}</td>
                        <td>{formatDateTime(mov.dateTime)}</td>
                        <td>
                          <div className="cell-primary">{mov.productName}</div>
                          <div className="cell-code">{mov.productCode}</div>
                        </td>
                        <td>
                          <MovementTypeBadge type={mov.type} />
                        </td>
                        <td className="num">
                          <strong>{mov.quantity}</strong>
                        </td>
                        <td className="text-muted">{mov.observation || '—'}</td>
                        <td>
                          {mov.reversed ? (
                            <span className="badge badge-muted">Estornada</span>
                          ) : mov.correctedMovementId !== null ? (
                            <span className="badge badge-warning">Estorno #{mov.correctedMovementId}</span>
                          ) : (
                            <span className="text-muted">Válida</span>
                          )}
                        </td>
                        <td className="actions-col">
                          {canReverse && (
                            <button
                              type="button"
                              className="btn btn-sm btn-secondary"
                              onClick={() => {
                                setReversingTarget(mov);
                                setReason('');
                                setReverseError(null);
                              }}
                            >
                              <RotateCcw size={14} />
                              <span>Estornar</span>
                            </button>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            <div className="pagination-bar">
              <span className="result-count">
                Página {pageData.number + 1} de {Math.max(pageData.totalPages, 1)}
              </span>
              <div className="row-actions">
                <button
                  type="button"
                  className="btn btn-sm btn-secondary"
                  disabled={page === 0}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                >
                  <ChevronLeft size={14} />
                  <span>Anterior</span>
                </button>
                <button
                  type="button"
                  className="btn btn-sm btn-secondary"
                  disabled={page + 1 >= pageData.totalPages}
                  onClick={() => setPage((p) => p + 1)}
                >
                  <span>Próxima</span>
                  <ChevronRight size={14} />
                </button>
              </div>
            </div>
          </>
        )}
      </section>

      <StockMovementModal
        open={movementModal.open}
        type={movementModal.type}
        products={products}
        onClose={() => setMovementModal((prev) => ({ ...prev, open: false }))}
        onSuccess={(message) => {
          onNotify('success', message);
          void Promise.all([loadMovements(), loadProducts()]);
        }}
      />

      <Modal
        open={Boolean(reversingTarget)}
        onClose={() => setReversingTarget(null)}
        title={`Estornar Movimentação #${reversingTarget?.id ?? ''}`}
        subtitle="Uma movimentação compensatória será registrada mantendo o histórico íntegro."
        maxWidth="sm"
      >
        <form onSubmit={handleReverse} className="form-stack">
          {reverseError && <div className="alert-error">{reverseError}</div>}

          <p className="confirm-text">
            Produto: <strong>{reversingTarget?.productName}</strong> ({reversingTarget?.quantity} un.)
          </p>

          <div className="form-field">
            <label htmlFor="reverse-reason">Justificativa obrigatória *</label>
            <textarea
              id="reverse-reason"
              rows={3}
              placeholder="Ex: Lançamento em duplicidade na NF-1029"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              required
            />
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-secondary" onClick={() => setReversingTarget(null)}>
              Cancelar
            </button>
            <button type="submit" className="btn btn-danger" disabled={reversing || !reason.trim()}>
              {reversing ? 'Estornando...' : 'Confirmar Estorno'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
