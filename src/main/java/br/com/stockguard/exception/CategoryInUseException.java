package br.com.stockguard.exception;

public class CategoryInUseException extends BusinessRuleException {
    public CategoryInUseException(Long categoryId) {
        super("Não é possível excluir a categoria " + categoryId + " porque existem produtos vinculados a ela.");
    }
}
