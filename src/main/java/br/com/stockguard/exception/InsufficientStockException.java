package br.com.stockguard.exception;

public class InsufficientStockException extends BusinessRuleException {
    public InsufficientStockException(int available, int requested) {
        super("Estoque insuficiente. Disponível: " + available + ", solicitado: " + requested);
    }
}
