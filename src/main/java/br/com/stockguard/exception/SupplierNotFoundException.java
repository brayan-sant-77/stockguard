package br.com.stockguard.exception;

public class SupplierNotFoundException extends ResourceNotFoundException {
    public SupplierNotFoundException(Long id) {
        super("Fornecedor não encontrado com id: " + id);
    }
}
