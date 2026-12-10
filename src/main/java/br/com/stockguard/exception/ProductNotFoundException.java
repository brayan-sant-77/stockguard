package br.com.stockguard.exception;

public class ProductNotFoundException extends ResourceNotFoundException {
    public ProductNotFoundException(Long id) {
        super("Produto não encontrado com id: " + id);
    }

    public ProductNotFoundException(String code) {
        super("Produto não encontrado com código: " + code);
    }
}
