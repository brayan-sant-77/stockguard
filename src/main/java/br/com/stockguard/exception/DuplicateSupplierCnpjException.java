package br.com.stockguard.exception;

public class DuplicateSupplierCnpjException extends DuplicateResourceException {
    public DuplicateSupplierCnpjException(String cnpj) {
        super("Já existe um fornecedor cadastrado com o CNPJ: " + cnpj);
    }
}
