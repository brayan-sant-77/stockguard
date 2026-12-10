import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  AlertTriangle,
  ArrowDownCircle,
  ArrowUpCircle,
  Boxes,
  PackageX,
  Plus,
  RefreshCw,
} from 'lucide-react';
import { ApiClientError } from '../api/client';
import { productsApi, reportsApi } from '../api/stockguardApi';
import { StockStatusBadge } from '../components/StatusBadge';
import { StockMovementModal } from '../components/StockMovementModal';
import type {
  MovementReportResponse,
  ProductResponse,
  StockAlertResponse,
  StockStatus,
  StockSummaryResponse,
} from '../types/api';
import { formatDateTime } from '../utils/formatters';

interface DashboardPageProps {
  onNotify: (type: 'success' | 'error', text: string) => void;
}

export function DashboardPage({ onNotify }: DashboardPageProps) {
  const [summary, setSummary] = useState<StockSummaryResponse | null>(null);
  const [alerts, setAlerts] = useState<StockAlertResponse[]>([]);
  const [alertFilter, setAlertFilter] = useState<StockStatus | 'ALL'>('ALL');
  const [movementReport, setMovementReport] = useState<MovementReportResponse | null>(null);
  const [products, setProducts] = useState<ProductResponse[]>([]);

  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [topLimit, setTopLimit] = useState('5');
  const [loading, setLoading] = useState(true);
  const [reportError, setReportError] = useState<string | null>(null);

  const [restockModalOpen, setRestockModalOpen] = useState(false);
  const [restockProductId, setRestockProductId] = useState<number | null>(null);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setReportError(null);
    try {
      const [summaryData, alertsData, reportData, productsPage] = await Promise.all([
        reportsApi.getStockSummary(),
        reportsApi.getStockAlerts(alertFilter === 'ALL' ? undefined : alertFilter),
        reportsApi.getMovementReport({
          startDate: startDate ? `${startDate}:00` : undefined,
          endDate: endDate ? `${endDate}:00` : undefined,
          topLimit: Number(topLimit) || 5,
        }),
        productsApi.list({ page: 0, size: 100, includeInactive: false }),
      ]);
      setSummary(summaryData);
      setAlerts(alertsData);
      setMovementReport(reportData);
      setProducts(productsPage.content);
    } catch (err) {
      const message = err instanceof ApiClientError ? err.message : 'Erro ao carregar dados do dashboard.';
      setReportError(message);
      onNotify('error', message);
    } finally {
      setLoading(false);
    }
  }, [alertFilter, startDate, endDate, topLimit, onNotify]);

  useEffect(() => {
    void loadDashboard();
  }, [loadDashboard]);

  function handleFilterSubmit(e: FormEvent) {
    e.preventDefault();
    void loadDashboard();
  }

  const maxCategoryCount =
    summary?.productsByCategory.reduce((max, item) => Math.max(max, item.productCount), 0) || 1;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard de Estoque</h1>
          <p className="page-subtitle">Visão geral de saldo, alertas de reposição e volume de movimentações.</p>
        </div>
        <button type="button" className="btn btn-secondary" onClick={() => void loadDashboard()} disabled={loading}>
          <RefreshCw size={16} />
          <span>Atualizar</span>
        </button>
      </div>

      {reportError && <div className="alert-error">{reportError}</div>}

      <section className="kpi-grid" aria-label="Resumo do estoque">
        <div className="kpi-card">
          <div className="kpi-icon kpi-icon-emerald">
            <Boxes size={20} />
          </div>
          <div>
            <div className="kpi-label">Produtos Ativos</div>
            <div className="kpi-value">{summary ? summary.totalProducts : '—'}</div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon kpi-icon-amber">
            <AlertTriangle size={20} />
          </div>
          <div>
            <div className="kpi-label">Estoque Baixo</div>
            <div className="kpi-value">{summary ? summary.lowStockProductsCount : '—'}</div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon kpi-icon-red">
            <PackageX size={20} />
          </div>
          <div>
            <div className="kpi-label">Sem Estoque</div>
            <div className="kpi-value">{summary ? summary.outOfStockProductsCount : '—'}</div>
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-icon kpi-icon-blue">
            <ArrowUpCircle size={20} />
          </div>
          <div>
            <div className="kpi-label">Entradas / Saídas (período)</div>
            <div className="kpi-value kpi-value-split">
              <span className="text-emerald">+{movementReport?.totalEntriesQuantity ?? 0}</span>
              <span className="text-muted">/</span>
              <span className="text-slate">-{movementReport?.totalExitsQuantity ?? 0}</span>
            </div>
          </div>
        </div>
      </section>

      <div className="dashboard-two-col">
        <section className="card">
          <div className="card-header">
            <div>
              <h2 className="card-title">Alertas de Reposição</h2>
              <p className="card-subtitle">Produtos ativos abaixo do estoque mínimo ou zerados.</p>
            </div>
            <div className="segmented-control">
              {(['ALL', 'OUT_OF_STOCK', 'LOW_STOCK'] as const).map((status) => (
                <button
                  key={status}
                  type="button"
                  className={`segmented-btn ${alertFilter === status ? 'segmented-btn-active' : ''}`}
                  onClick={() => setAlertFilter(status)}
                >
                  {status === 'ALL' ? 'Todos' : status === 'OUT_OF_STOCK' ? 'Zerados' : 'Baixos'}
                </button>
              ))}
            </div>
          </div>

          {loading ? (
            <div className="empty-state">Carregando alertas...</div>
          ) : alerts.length === 0 ? (
            <div className="empty-state">Nenhum alerta de estoque encontrado para este filtro.</div>
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Produto</th>
                    <th>Categoria</th>
                    <th className="num">Atual / Mín.</th>
                    <th>Situação</th>
                    <th className="actions-col">Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {alerts.map((alert) => (
                    <tr key={alert.productId}>
                      <td>
                        <div className="cell-primary">{alert.productName}</div>
                        <div className="cell-code">{alert.productCode}</div>
                      </td>
                      <td>{alert.categoryName}</td>
                      <td className="num">
                        <strong>{alert.stockQuantity}</strong> / {alert.minimumStock}
                      </td>
                      <td>
                        <StockStatusBadge status={alert.status} />
                      </td>
                      <td className="actions-col">
                        <button
                          type="button"
                          className="btn btn-sm btn-primary"
                          onClick={() => {
                            setRestockProductId(alert.productId);
                            setRestockModalOpen(true);
                          }}
                        >
                          <Plus size={14} />
                          <span>Repor</span>
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="card">
          <div className="card-header">
            <div>
              <h2 className="card-title">Distribuição por Categoria</h2>
              <p className="card-subtitle">Quantidade de produtos ativos cadastrados por categoria.</p>
            </div>
          </div>

          {!summary || summary.productsByCategory.length === 0 ? (
            <div className="empty-state">Nenhuma categoria cadastrada.</div>
          ) : (
            <div className="category-bars">
              {summary.productsByCategory.map((cat) => (
                <div key={cat.categoryId} className="category-bar-item">
                  <div className="category-bar-meta">
                    <span>{cat.categoryName}</span>
                    <strong>{cat.productCount}</strong>
                  </div>
                  <div className="category-bar-track">
                    <div
                      className="category-bar-fill"
                      style={{ width: `${Math.max((cat.productCount / maxCategoryCount) * 100, 4)}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>

      <section className="card">
        <div className="card-header card-header-wrap">
          <div>
            <h2 className="card-title">Relatório de Movimentações por Período</h2>
            <p className="card-subtitle">
              {movementReport
                ? `Período: ${formatDateTime(movementReport.startDate)} até ${formatDateTime(movementReport.endDate)} — ${movementReport.entriesCount} entradas e ${movementReport.exitsCount} saídas`
                : 'Consolidado de movimentações e ranking de produtos'}
            </p>
          </div>

          <form onSubmit={handleFilterSubmit} className="inline-filter-form">
            <label className="inline-field">
              <span>Início</span>
              <input type="datetime-local" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
            </label>
            <label className="inline-field">
              <span>Fim</span>
              <input type="datetime-local" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
            </label>
            <label className="inline-field inline-field-xs">
              <span>Top</span>
              <input
                type="number"
                min={1}
                max={50}
                value={topLimit}
                onChange={(e) => setTopLimit(e.target.value)}
              />
            </label>
            <button type="submit" className="btn btn-secondary btn-sm">
              Aplicar
            </button>
          </form>
        </div>

        {!movementReport || movementReport.topMovedProducts.length === 0 ? (
          <div className="empty-state">Nenhuma movimentação registrada no período selecionado.</div>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Produto</th>
                  <th>Código SKU</th>
                  <th className="num">Operações</th>
                  <th className="num">Volume Movimentado</th>
                </tr>
              </thead>
              <tbody>
                {movementReport.topMovedProducts.map((item) => (
                  <tr key={item.productId}>
                    <td className="cell-primary">{item.productName}</td>
                    <td>
                      <span className="cell-code">{item.productCode}</span>
                    </td>
                    <td className="num">{item.movementsCount}</td>
                    <td className="num">
                      <span className="volume-pill">
                        <ArrowDownCircle size={14} />
                        {item.totalQuantityMoved} un.
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <StockMovementModal
        open={restockModalOpen}
        type="ENTRY"
        products={products}
        initialProductId={restockProductId}
        onClose={() => setRestockModalOpen(false)}
        onSuccess={(message) => {
          onNotify('success', message);
          void loadDashboard();
        }}
      />
    </div>
  );
}
