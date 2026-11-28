package br.com.stockguard.domain.model;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa uma empresa ou pessoa que fornece produtos;
public class Supplier {
    private Long id;
    private String companyName;
    private String cnpj;
    private String email;
    private String phone;

    public Supplier(String companyName, String cnpj, String email, String phone) {
        this.companyName = checkNotNull(companyName, "Razão social não pode ser nula");
        checkArgument(!companyName.isBlank(), "A razão social não pode ficar vazia");

        this.cnpj = checkNotNull(cnpj, "O CNPJ não pode ser nulo");
        checkArgument(!cnpj.isBlank(), "O CNPJ não pode ficar em branco");

        this.email = checkNotNull(email, "O email não pode ser nulo");
        checkArgument(!email.isBlank(), "O email não pode ser vazio");

        this.phone = phone;
    }

    public Supplier(String companyName, String cnpj, String email) {
        this(companyName, cnpj, email, null);
    }

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
