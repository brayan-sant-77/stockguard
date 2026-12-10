package br.com.stockguard.exception;

public class CategoryNotFoundException extends ResourceNotFoundException {
    public CategoryNotFoundException(Long id) {
        super("Categoria não encontrada com id: " + id);
    }
}
