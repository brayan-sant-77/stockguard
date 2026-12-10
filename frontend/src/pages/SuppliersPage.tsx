import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Pencil, Plus, Search, Trash2 } from 'lucide-react';
import { ApiClientError } from '../api/client';
import { suppliersApi } from '../api/stockguardApi';
import { Modal } from '../components/Modal';
import type { SupplierResponse } from '../types/api';
import { formatCnpj } from '../utils/formatters';

interface SuppliersPageProps {
  onNotify: (type: 'success' | 'error', text: string) => void;
}

export function SuppliersPage({ onNotify }: SuppliersPageProps) {
  const [suppliers, setSuppliers] = useState<SupplierResponse[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<SupplierResponse | null>(null);
  const [companyName, setCompanyName] = useState('');
  const [cnpj, setCnpj] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  const [deletingTarget, setDeletingTarget] = useState<SupplierResponse | null>(null);
  const [deleting, setDeleting] = useState(false);

  const loadSuppliers = useCallback(async () => {
    setLoading(true);
    try {
      setSuppliers(await suppliersApi.list());
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Erro ao carregar fornecedores.');
    } finally {
      setLoading(false);
    }
  }, [onNotify]);

  useEffect(() => {
    void loadSuppliers();
  }, [loadSuppliers]);

  function openCreate() {
    setEditing(null);
    setCompanyName('');
    setCnpj('');
    setEmail('');
    setPhone('');
    setFormError(null);
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEdit(supplier: SupplierResponse) {
    setEditing(supplier);
    setCompanyName(supplier.companyName);
    setCnpj(formatCnpj(supplier.cnpj));
    setEmail(supplier.email);
    setPhone(supplier.phone ?? '');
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
      const payload = {
        companyName: companyName.trim(),
        cnpj: cnpj.trim(),
        email: email.trim(),
        phone: phone.trim() || null,
      };
      if (editing) {
        await suppliersApi.update(editing.id, payload);
        onNotify('success', 'Fornecedor atualizado com sucesso.');
      } else {
        await suppliersApi.create(payload);
        onNotify('success', 'Fornecedor cadastrado com sucesso.');
      }
      setModalOpen(false);
      await loadSuppliers();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setFormError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setFormError('Erro inesperado ao salvar fornecedor.');
      }
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete() {
    if (!deletingTarget) return;
    setDeleting(true);
    try {
      await suppliersApi.remove(deletingTarget.id);
      onNotify('success', 'Fornecedor removido com sucesso.');
      setDeletingTarget(null);
      await loadSuppliers();
    } catch (err) {
      onNotify('error', err instanceof ApiClientError ? err.message : 'Não foi possível remover o fornecedor.');
      setDeletingTarget(null);
    } finally {
      setDeleting(false);
    }
  }

  const filtered = suppliers.filter((s) =>
    `${s.companyName} ${s.cnpj} ${s.email}`.toLowerCase().includes(search.trim().toLowerCase()),
  );

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Fornecedores</h1>
          <p className="page-subtitle">Cadastre parceiros comerciais com validação automática de CNPJ.</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={openCreate}>
          <Plus size={16} />
          <span>Novo Fornecedor</span>
        </button>
      </div>

      <section className="card">
        <div className="toolbar">
          <div className="search-input-wrap">
            <Search size={16} />
            <input
              type="text"
              placeholder="Buscar por razão social, CNPJ ou e-mail..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <span className="result-count">{filtered.length} fornecedor(es)</span>
        </div>

        {loading ? (
          <div className="empty-state">Carregando fornecedores...</div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">Nenhum fornecedor encontrado.</div>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Razão Social</th>
                  <th>CNPJ</th>
                  <th>E-mail</th>
                  <th>Telefone</th>
                  <th className="actions-col">Ações</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((supplier) => (
                  <tr key={supplier.id}>
                    <td className="cell-primary">{supplier.companyName}</td>
                    <td className="cell-code">{formatCnpj(supplier.cnpj)}</td>
                    <td>{supplier.email}</td>
                    <td className="text-muted">{supplier.phone || '—'}</td>
                    <td className="actions-col">
                      <div className="row-actions">
                        <button
                          type="button"
                          className="btn btn-sm btn-secondary"
                          onClick={() => openEdit(supplier)}
                          aria-label={`Editar ${supplier.companyName}`}
                        >
                          <Pencil size={14} />
                        </button>
                        <button
                          type="button"
                          className="btn btn-sm btn-danger-outline"
                          onClick={() => setDeletingTarget(supplier)}
                          aria-label={`Excluir ${supplier.companyName}`}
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
        title={editing ? 'Editar Fornecedor' : 'Novo Fornecedor'}
        maxWidth="md"
      >
        <form onSubmit={handleSubmit} className="form-stack">
          {formError && <div className="alert-error">{formError}</div>}

          <div className="form-field">
            <label htmlFor="sup-name">Razão Social *</label>
            <input
              id="sup-name"
              type="text"
              maxLength={150}
              value={companyName}
              onChange={(e) => setCompanyName(e.target.value)}
              required
            />
            {fieldErrors.companyName && <span className="field-error">{fieldErrors.companyName}</span>}
          </div>

          <div className="form-grid-2">
            <div className="form-field">
              <label htmlFor="sup-cnpj">CNPJ *</label>
              <input
                id="sup-cnpj"
                type="text"
                placeholder="11.222.333/0001-81"
                value={cnpj}
                onChange={(e) => setCnpj(e.target.value)}
                required
              />
              {fieldErrors.cnpj && <span className="field-error">{fieldErrors.cnpj}</span>}
            </div>

            <div className="form-field">
              <label htmlFor="sup-phone">Telefone</label>
              <input
                id="sup-phone"
                type="text"
                maxLength={30}
                placeholder="(11) 99999-0000"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
              />
              {fieldErrors.phone && <span className="field-error">{fieldErrors.phone}</span>}
            </div>
          </div>

          <div className="form-field">
            <label htmlFor="sup-email">E-mail *</label>
            <input
              id="sup-email"
              type="email"
              maxLength={150}
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
            {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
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
        title="Excluir Fornecedor"
        subtitle="Fornecedores associados a produtos não podem ser excluídos."
        maxWidth="sm"
      >
        <p className="confirm-text">
          Tem certeza que deseja excluir o fornecedor <strong>{deletingTarget?.companyName}</strong>?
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
