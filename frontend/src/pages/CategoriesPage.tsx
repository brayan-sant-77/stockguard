import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Search, Trash2 } from 'lucide-react';
import { ApiClientError } from '../api/client';
import { categoriesApi } from '../api/stockguardApi';
import { Modal } from '../components/Modal';
import type { CategoryResponse } from '../types/api';

interface CategoriesPageProps {
  onNotify: (type: 'success' | 'error', text: string) => void;
}

export function CategoriesPage({ onNotify }: CategoriesPageProps) {
  const [categories, setCategories] = useState<CategoryResponse[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<CategoryResponse | null>(null);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  const [deletingTarget, setDeletingTarget] = useState<CategoryResponse | null>(null);
  const [deleting, setDeleting] = useState(false);

  const loadCategories = useCallback(async () => {
    setLoading(true);
    try {
      const list = await categoriesApi.list();
      setCategories(list);
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar categorias.');
    } finally {
      setLoading(false);
    }
  }, [onNotify]);

  useEffect(() => {
    void loadCategories();
  }, [loadCategories]);

  function openCreate() {
    setEditing(null);
    setName('');
    setDescription('');
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(cat: CategoryResponse) {
    setEditing(cat);
    setName(cat.name);
    setDescription(cat.description ?? '');
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setFormError(null);
    setFieldErrors({});

    try {
      const payload = { name: name.trim(), description: description.trim() || null };
      if (editing) {
        await categoriesApi.update(editing.id, payload);
        onNotify('success', 'Categoria atualizada com sucesso.');
      } else {
        await categoriesApi.create(payload);
        onNotify('success', 'Categoria cadastrada com sucesso.');
      }
      setModalOpen(false);
      await loadCategories();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setFormError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setFormError('Erro inesperado ao salvar categoria.');
      }
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete() {
    if (!deletingTarget) return;
    setDeleting(true);
    try {
      await categoriesApi.remove(deletingTarget.id);
      onNotify('success', 'Categoria removida com sucesso.');
      setDeletingTarget(null);
      await loadCategories();
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Não foi possível remover a categoria.');
      setDeletingTarget(null);
    } finally {
      setDeleting(false);
    }
  }

  const filtered = categories.filter((c) =>
    `${c.name} ${c.description ?? ''}`.toLowerCase().includes(search.trim().toLowerCase()),
  );

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Categorias</h1>
          <p className="page-subtitle">Organize os produtos por classificação única.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          <Plus size={16} />
          <span>Nova Categoria</span>
        </button>
      </div>

      <section className="card">
        <div className="toolbar">
          <div className="search-input-wrap">
            <Search size={16} />
            <input
              type="text"
              placeholder="Buscar por nome ou descrição..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <span className="result-count">{filtered.length} categoria(s)</span>
        </div>

        {loading ? (
          <div className="empty-state">Carregando categorias...</div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">Nenhuma categoria encontrada.</div>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nome</th>
                  <th>Descrição</th>
                  <th className="actions-col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((category) => (
                  <tr key={category.id}>
                    <td className="cell-code">#{category.id}</td>
                    <td className="cell-primary">{category.name}</td>
                    <td className="text-muted">{category.description || '—'}</td>
                    <td className="actions-col">
                      <div className="row-actions">
                        <button
                          type="button"
                          className="btn btn-sm btn-secondary"
                          onClick={() => openEdit(category)}
                          aria-label={`Editar ${category.name}`}
                        >
                          <Pencil size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger-outline"
                          onClick={() => setDeletingTarget(category)}
                          aria-label={`Excluir ${category.name}`}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editing ? 'Editar Categoria' : 'Nova Categoria'}
        maxWidth="sm"
      >
        <form onSubmit={handleSubmit} className="form-stack">
          {formError && <div className="alert-error">{formError}</div>}

          <div className="form-field">
            <label htmlFor="cat-name">Nome *</label>
            <input
              id="cat-name"
              type="text"
              maxLength={120}
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
            {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
          </div>

          <div className="form-field">
            <label htmlFor="cat-desc">Descrição</label>
            <textarea
              id="cat-desc"
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancelar
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Salvando...' : editing ? 'Salvar Alterações' : 'Cadastrar'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal
        open={Boolean(deletingTarget)}
        onClose={() => setDeletingTarget(null)}
        title="Excluir Categoria"
        subtitle="Categorias vinculadas a produtos não podem ser removidas."
        maxWidth="sm"
      >
        <p className="confirm-text">
          Tem certeza que deseja excluir a categoria <strong>{deletingTarget?.name}</strong>?
        </p>
        <div className="modal-actions">
          <button type="button" className="btn btn-secondary" onClick={() => setDeletingTarget(null)}>
            Cancelar
          </button>
          <button type="button" className="btn btn-danger" onClick={() => void handleDelete()} disabled={deleting}>
            {deleting ? 'Excluindo...' : 'Excluir'}
          </button>
        </div>
      </Modal>
    </div>
  );
}
