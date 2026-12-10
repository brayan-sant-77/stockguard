package br.com.stockguard.exception;

public class StockMovementNotFoundException extends ResourceNotFoundException {
    public StockMovementNotFoundException(Long id) {
        super("Movimentação de estoque não encontrada com id: " + id);
    }
}
