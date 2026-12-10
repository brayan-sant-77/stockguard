package br.com.stockguard.exception;

public class DuplicateCategoryNameException extends DuplicateResourceException {
    public DuplicateCategoryNameException(String name) {
        super("Já existe uma categoria cadastrada com o nome: " + name);
    }
}
