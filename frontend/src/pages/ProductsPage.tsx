import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  ArrowDownCircle,
  ArrowUpCircle,
  ChevronLeft,
  ChevronRight,
  Pencil,
  Plus,
  Search,
  Trash2,
} from 'lucide-react';
import { ApiClientError } from '../api/client';
import { categoriesApi, productsApi, suppliersApi } from '../api/stockguardApi';
import { Modal } from '../components/Modal';
import { StockStatusBadge } from '../components/StatusBadge';
import { StockMovementModal } from '../components/StockMovementModal';
import type {
  CategoryResponse,
  PageResponse,
  ProductResponse,
  SupplierResponse,
  TypeOfMovement,
} from '../types/api';
import { formatCurrency } from '../utils/formatters';

interface ProductsPageProps {
  onNotify: (type: 'success' | 'error', text: string) => void;
}

export function ProductsPage({ onNotify }: ProductsPageProps) {
  const [pageData, setPageData] = useState<PageResponse<ProductResponse>>({
    content: [],
    number: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
  });
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [nameFilter, setNameFilter] = useState('');
  const [codeFilter, setCodeFilter] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [supplierFilter, setSupplierFilter] = useState('');
  const [minPriceFilter, setMinPriceFilter] = useState('');
  const [maxPriceFilter, setMaxPriceFilter] = useState('');
  const [includeInactive, setIncludeInactive] = useState(false);
  const [page, setPage] = useState(0);

  // Create / Edit modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<ProductResponse | null>(null);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [code, setCode] = useState('');
  const [price, setPrice] = useState('');
  const [stockQuantity, setStockQuantity] = useState('0');
  const [minimumStock, setMinimumStock] = useState('0');
  const [categoryId, setCategoryId] = useState('');
  const [selectedSupplierIds, setSelectedSupplierIds] = useState<number[]>([]);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  // Delete modal
  const [deletingTarget, setDeletingTarget] = useState<ProductResponse | null>(null);
  const [deleting, setDeleting] = useState(false);

  // Quick stock modal
  const [movementModal, setMovementModal] = useState<{
    open: boolean;
    type: TypeOfMovement;
    productId: number | null;
  }>({ open: false, type: 'ENTRY', productId: null });

  const loadMetadata = useCallback(async () => {
    try {
      const [cats, sups] = await Promise.all([categoriesApi.list(), suppliersApi.list()]);
      setCategories(cats);
      setSuppliers(sups);
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar categorias e fornecedores.');
    }
  }, [onNotify]);

  const loadProducts = useCallback(async () => {
    setLoading(true);
    try {
      const result = await productsApi.list({
        name: nameFilter.trim() || undefined,
        code: codeFilter.trim() || undefined,
        categoryId: categoryFilter ? Number(categoryFilter) : undefined,
        supplierId: supplierFilter ? Number(supplierFilter) : undefined,
        minPrice: minPriceFilter !== '' ? Number(minPriceFilter) : undefined,
        maxPrice: maxPriceFilter !== '' ? Number(maxPriceFilter) : undefined,
        includeInactive,
        page,
        size: 10,
      });
      setPageData(result);
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar produtos.');
    } finally {
      setLoading(false);
    }
  }, [nameFilter, codeFilter, categoryFilter, supplierFilter, minPriceFilter, maxPriceFilter, includeInactive, page, onNotify]);

  useEffect(() => {
    void loadMetadata();
  }, [loadMetadata]);

  useEffect(() => {
    void loadProducts();
  }, [loadProducts]);

  function handleFilterSubmit(e: FormEvent) {
    e.preventDefault();
    setPage(0);
    void loadProducts();
  }

  function clearFilters() {
    setNameFilter('');
    setCodeFilter('');
    setCategoryFilter('');
    setSupplierFilter('');
    setMinPriceFilter('');
    setMaxPriceFilter('');
    setIncludeInactive(false);
    setPage(0);
  }

  function openCreate() {
    setEditing(null);
    setName('');
    setDescription('');
    setCode('');
    setPrice('');
    setStockQuantity('0');
    setMinimumStock('5');
    setCategoryId(categories[0] ? String(categories[0].id) : '');
    setSelectedSupplierIds([]);
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(product: ProductResponse) {
    setEditing(product);
    setName(product.name);
    setDescription(product.description ?? '');
    setCode(product.code);
    setPrice(String(product.price));
    setStockQuantity(String(product.stockQuantity));
    setMinimumStock(String(product.minimumStock));
    setCategoryId(String(product.category.id));
    setSelectedSupplierIds(product.suppliers.map((s) => s.id));
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function toggleSupplier(id: number) {
    setSelectedSupplierIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id],
    );
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setFormError(null);
    setFieldErrors({});

    try {
      if (editing) {
        await productsApi.update(editing.id, {
          name: name.trim(),
          description: description.trim() || null,
          price: Number(price),
          minimumStock: Number(minimumStock),
          categoryId: Number(categoryId),
          supplierIds: selectedSupplierIds,
        });
        onNotify('success', 'Produto atualizado com sucesso.');
      } else {
        await productsApi.create({
          name: name.trim(),
          description: description.trim() || null,
          code: code.trim(),
          price: Number(price),
          stockQuantity: Number(stockQuantity),
          minimumStock: Number(minimumStock),
          categoryId: Number(categoryId),
          supplierIds: selectedSupplierIds,
        });
        onNotify('success', 'Produto cadastrado com sucesso.');
      }
      setModalOpen(false);
      await loadProducts();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setFormError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setFormError('Erro inesperado ao salvar produto.');
      }
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete() {
    if (!deletingTarget) return;
    setDeleting(true);
    try {
      await productsApi.remove(deletingTarget.id);
      onNotify('success', 'Produto removido ou inativado com sucesso.');
      setDeletingTarget(null);
      await loadProducts();
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Não foi possível remover o produto.');
      setDeletingTarget(null);
    } finally {
      setDeleting(false);
    }
  }

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Produtos</h1>
          <p className="page-subtitle">Catálogo de itens com controle de SKU, estoque mínimo e fornecedores.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          <Plus size={16} />
          <span>Novo Produto</span>
        </button>
      </div>

      <section className="card">
        <form onSubmit={handleFilterSubmit} className="filter-panel">
          <div className="filter-grid">
            <div className="form-field">
              <label htmlFor="f-name">Nome</label>
              <div className="search-input-wrap">
                <Search size={15} />
                <input
                  id="f-name"
                  type="text"
                  placeholder="Buscar nome..."
                  value={nameFilter}
                  onChange={(e) => {
                    setNameFilter(e.target.value);
                    setPage(0);
                  }}
                />
              </div>
            </div>

            <div className="form-field">
              <label htmlFor="f-code">Código SKU</label>
              <input
                id="f-code"
                type="text"
                placeholder="Ex: ARZ-001"
                value={codeFilter}
                onChange={(e) => {
                  setCodeFilter(e.target.value);
                  setPage(0);
                }}
              />
            </div>

            <div className="form-field">
              <label htmlFor="f-cat">Categoria</label>
              <select
                id="f-cat"
                value={categoryFilter}
                onChange={(e) => {
                  setCategoryFilter(e.target.value);
                  setPage(0);
                }}
              >
                <option value="">Todas</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="f-sup">Fornecedor</label>
              <select
                id="f-sup"
                value={supplierFilter}
                onChange={(e) => {
                  setSupplierFilter(e.target.value);
                  setPage(0);
                }}
              >
                <option value="">Todos</option>
                {suppliers.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.companyName}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="f-min">Preço mín.</label>
              <input
                id="f-min"
                type="number"
                step="0.01"
                min="0"
                placeholder="0,00"
                value={minPriceFilter}
                onChange={(e) => {
                  setMinPriceFilter(e.target.value);
                  setPage(0);
                }}
              />
            </div>

            <div className="form-field">
              <label htmlFor="f-max">Preço máx.</label>
              <input
                id="f-max"
                type="number"
                step="0.01"
                min="0"
                placeholder="999,99"
                value={maxPriceFilter}
                onChange={(e) => {
                  setMaxPriceFilter(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>

          <div className="filter-footer">
            <label className="checkbox-inline">
              <input
                type="checkbox"
                checked={includeInactive}
                onChange={(e) => {
                  setIncludeInactive(e.target.checked);
                  setPage(0);
                }}
              />
              <span>Incluir produtos inativos</span>
            </label>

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
          <div className="empty-state">Carregando produtos...</div>
        ) : pageData.content.length === 0 ? (
          <div className="empty-state">Nenhum produto encontrado para os filtros aplicados.</div>
        ) : (
          <>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Produto</th>
                    <th>Categoria</th>
                    <th className="num">Preço</th>
                    <th className="num">Estoque / Mín.</th>
                    <th>Situação</th>
                    <th>Fornecedores</th>
                    <th className="actions-col">Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {pageData.content.map((product) => (
                    <tr key={product.id} className={!product.active ? 'row-inactive' : ''}>
                      <td>
                        <div className="cell-primary">{product.name}</div>
                        <div className="cell-code">{product.code}</div>
                      </td>
                      <td>{product.category.name}</td>
                      <td className="num">{formatCurrency(product.price)}</td>
                      <td className="num">
                        <strong>{product.stockQuantity}</strong> / {product.minimumStock}
                      </td>
                      <td>
                        <StockStatusBadge status={product.stockStatus} active={product.active} />
                      </td>
                      <td>
                        {product.suppliers.length === 0 ? (
                          <span className="text-muted">—</span>
                        ) : (
                          <div className="chip-list">
                            {product.suppliers.map((s) => (
                              <span key={s.id} className="chip">
                                {s.companyName}
                              </span>
                            ))}
                          </div>
                        )}
                      </td>
                      <td className="actions-col">
                        <div className="row-actions">
                          {product.active && (
                            <>
                              <button
                                type="button"
                                className="btn btn-sm btn-secondary"
                                title="Registrar entrada"
                                onClick={() =>
                                  setMovementModal({ open: true, type: 'ENTRY', productId: product.id })
                                }
                              >
                                <ArrowUpCircle size={14} className="text-emerald" />
                              </button>
                              <button
                                type="button"
                                className="btn btn-sm btn-secondary"
                                title="Registrar saída"
                                onClick={() =>
                                  setMovementModal({ open: true, type: 'EXIT', productId: product.id })
                                }
                              >
                                <ArrowDownCircle size={14} className="text-slate" />
                              </button>
                              <button
                                type="button"
                                className="btn btn-sm btn-secondary"
                                title="Editar produto"
                                onClick={() => openEdit(product)}
                              >
                                <Pencil size={14} />
                              </button>
                              <button
                                type="button"
                                className="btn btn-sm btn-danger-outline"
                                title="Excluir ou inativar"
                                onClick={() => setDeletingTarget(product)}
                              >
                                <Trash2 size={14} />
                              </button>
                            </>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination-bar">
              <span className="result-count">
                Total: {pageData.totalElements} produto(s) — Página {pageData.number + 1} de{' '}
                {Math.max(pageData.totalPages, 1)}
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

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editing ? 'Editar Produto' : 'Novo Produto'}
        subtitle={
          editing
            ? 'Código SKU e saldo atual são protegidos; use movimentações para alterar quantidades.'
            : 'Preencha os dados cadastrais e associe uma categoria.'
        }
        maxWidth="lg"
      >
        <form onSubmit={handleSubmit} className="form-stack">
          {formError && <div className="alert-error">{formError}</div>}

          <div className="form-grid-2">
            <div className="form-field">
              <label htmlFor="prod-name">Nome *</label>
              <input
                id="prod-name"
                type="text"
                maxLength={150}
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
              {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
            </div>

            <div className="form-field">
              <label htmlFor="prod-code">Código SKU *</label>
              <input
                id="prod-code"
                type="text"
                maxLength={60}
                value={code}
                onChange={(e) => setCode(e.target.value)}
                disabled={Boolean(editing)}
                required
              />
              {fieldErrors.code && <span className="field-error">{fieldErrors.code}</span>}
            </div>
          </div>

          <div className="form-field">
            <label htmlFor="prod-desc">Descrição</label>
            <textarea
              id="prod-desc"
              rows={2}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <div className="form-grid-3">
            <div className="form-field">
              <label htmlFor="prod-price">Preço (R$) *</label>
              <input
                id="prod-price"
                type="number"
                step="0.01"
                min="0"
                value={price}
                onChange={(e) => setPrice(e.target.value)}
                required
              />
              {fieldErrors.price && <span className="field-error">{fieldErrors.price}</span>}
            </div>

            {!editing && (
              <div className="form-field">
                <label htmlFor="prod-qty">Estoque Inicial *</label>
                <input
                  id="prod-qty"
                  type="number"
                  min="0"
                  step="1"
                  value={stockQuantity}
                  onChange={(e) => setStockQuantity(e.target.value)}
                  required
                />
                {fieldErrors.stockQuantity && <span className="field-error">{fieldErrors.stockQuantity}</span>}
              </div>
            )}

            <div className="form-field">
              <label htmlFor="prod-min">Estoque Mínimo *</label>
              <input
                id="prod-min"
                type="number"
                min="0"
                step="1"
                value={minimumStock}
                onChange={(e) => setMinimumStock(e.target.value)}
                required
              />
              {fieldErrors.minimumStock && <span className="field-error">{fieldErrors.minimumStock}</span>}
            </div>
          </div>

          <div className="form-field">
            <label htmlFor="prod-cat">Categoria *</label>
            <select
              id="prod-cat"
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              required
            >
              <option value="">Selecione uma categoria...</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
            {fieldErrors.categoryId && <span className="field-error">{fieldErrors.categoryId}</span>}
          </div>

          <div className="form-field">
            <label>Fornecedores associados</label>
            {suppliers.length === 0 ? (
              <span className="field-hint">Nenhum fornecedor cadastrado.</span>
            ) : (
              <div className="supplier-checklist">
                {suppliers.map((s) => (
                  <label key={s.id} className="checkbox-inline">
                    <input
                      type="checkbox"
                      checked={selectedSupplierIds.includes(s.id)}
                      onChange={() => toggleSupplier(s.id)}
                    />
                    <span>{s.companyName}</span>
                  </label>
                ))}
              </div>
            )}
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancelar
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving || !categoryId}>
              {saving ? 'Salvando...' : editing ? 'Salvar Alterações' : 'Cadastrar Produto'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(deletingTarget)}
        onClose={() => setDeletingTarget(null)}
        title="Remover ou Inativar Produto"
        subtitle="Produtos sem histórico são excluídos; produtos com movimentações são inativados para preservar a auditoria."
        maxWidth="sm"
      >
        <p className="confirm-text">
          Deseja remover/inativar o produto <strong>{deletingTarget?.name}</strong> ({deletingTarget?.code})?
        </p>
        <div className="modal-actions">
          <button type="button" className="btn btn-secondary" onClick={() => setDeletingTarget(null)}>
            Cancelar
          </button>
          <button type="button" className="btn btn-danger" onClick={() => void handleDelete()} disabled={deleting}>
            {deleting ? 'Processando...' : 'Confirmar'}
          </button>
        </div>
      </Modal>

      <StockMovementModal
        open={movementModal.open}
        type={movementModal.type}
        products={pageData.content}
        initialProductId={movementModal.productId}
        onClose={() => setMovementModal((prev) => ({ ...prev, open: false }))}
        onSuccess={(message) => {
          onNotify('success', message);
          void loadProducts();
        }}
      />
    </div>
  );
}
