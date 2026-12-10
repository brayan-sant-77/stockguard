package br.com.stockguard.exception;

public class SupplierInUseException extends BusinessRuleException {
    public SupplierInUseException(Long supplierId) {
        super("Não é possível excluir o fornecedor " + supplierId + " porque existem produtos vinculados a ele.");
    }
}
