package br.com.stockguard.exception;

public class DuplicateProductCodeException extends DuplicateResourceException {
    public DuplicateProductCodeException(String code) {
        super("Já existe um produto cadastrado com o código: " + code);
    }
}
