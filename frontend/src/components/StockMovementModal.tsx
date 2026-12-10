import { useEffect, useState, type FormEvent } from 'react';
import { ApiClientError } from '../api/client';
import { stockApi } from '../api/stockguardApi';
import type { ProductResponse, TypeOfMovement } from '../types/api';
import { Modal } from './Modal';

interface StockMovementModalProps {
  open: boolean;
  type: TypeOfMovement;
  products: ProductResponse[];
  initialProductId?: number | null;
  onClose: () => void;
  onSuccess: (message: string) => void;
}

export function StockMovementModal({
  open,
  type,
  products,
  initialProductId,
  onClose,
  onSuccess,
}: StockMovementModalProps) {
  const activeProducts = products.filter((p) => p.active);
  const [productId, setProductId] = useState<string>('');
  const [quantity, setQuantity] = useState<string>('1');
  const [observation, setObservation] = useState<string>('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  useEffect(() => {
    if (!open) return;
    setProductId(initialProductId ? String(initialProductId) : activeProducts[0] ? String(activeProducts[0].id) : '');
    setQuantity('1');
    setObservation('');
    setError(null);
    setFieldErrors({});
  }, [open, initialProductId, products]);

  const selectedProduct = activeProducts.find((p) => p.id === Number(productId));

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    setFieldErrors({});

    try {
      const payload = {
        productId: Number(productId),
        quantity: Number(quantity),
        observation: observation.trim() || null,
      };

      if (type === 'ENTRY') {
        await stockApi.registerEntry(payload);
        onSuccess('Entrada de estoque registrada com sucesso.');
      } else {
        await stockApi.registerExit(payload);
        onSuccess('Saída de estoque registrada com sucesso.');
      }
      onClose();
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
        setFieldErrors(err.fieldErrors);
      } else {
        setError('Erro inesperado ao registrar movimentação.');
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={type === 'ENTRY' ? 'Registrar Entrada de Estoque' : 'Registrar Saída de Estoque'}
      subtitle={
        type === 'ENTRY'
          ? 'Adiciona unidades ao saldo disponível de um produto ativo.'
          : 'Retira unidades do estoque validando o saldo disponível.'
      }
      maxWidth="sm"
    >
      <form onSubmit={handleSubmit} className="form-stack">
        {error && <div className="alert-error">{error}</div>}

        <div className="form-field">
          <label htmlFor="movement-product">Produto *</label>
          <select
            id="movement-product"
            value={productId}
            onChange={(e) => setProductId(e.target.value)}
            required
          >
            <option value="">Selecione um produto...</option>
            {activeProducts.map((p) => (
              <option key={p.id} value={p.id}>
                {p.code} — {p.name} (Saldo: {p.stockQuantity})
              </option>
            ))}
          </select>
          {fieldErrors.productId && <span className="field-error">{fieldErrors.productId}</span>}
          {selectedProduct && (
            <span className="field-hint">
              Saldo atual: <strong>{selectedProduct.stockQuantity}</strong> un. | Estoque mínimo:{' '}
              <strong>{selectedProduct.minimumStock}</strong> un.
            </span>
          )}
        </div>

        <div className="form-field">
          <label htmlFor="movement-qty">Quantidade *</label>
          <input
            id="movement-qty"
            type="number"
            min={1}
            step={1}
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
            required
          />
          {fieldErrors.quantity && <span className="field-error">{fieldErrors.quantity}</span>}
        </div>

        <div className="form-field">
          <label htmlFor="movement-obs">Observação</label>
          <textarea
            id="movement-obs"
            rows={3}
            placeholder={type === 'ENTRY' ? 'Ex: Reposição lote NF-1029' : 'Ex: Venda pedido #458'}
            value={observation}
            onChange={(e) => setObservation(e.target.value)}
          />
        </div>

        <div className="modal-actions">
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Cancelar
          </button>
          <button
            type="submit"
            className={`btn ${type === 'ENTRY' ? 'btn-primary' : 'btn-dark'}`}
            disabled={submitting || !productId}
          >
            {submitting ? 'Salvando...' : type === 'ENTRY' ? 'Confirmar Entrada' : 'Confirmar Saída'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
