package br.com.stockguard.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa uma empresa ou pessoa que fornece produtos.
@Entity
@Table(name = "suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(nullable = false, unique = true, length = 20)
    private String cnpj;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 30)
    private String phone;

    protected Supplier() {
    }

    public Supplier(String companyName, String cnpj, String email, String phone) {
        validateFields(companyName, cnpj, email);
        this.companyName = companyName.trim();
        this.cnpj = cnpj.trim();
        this.email = email.trim();
        this.phone = phone;
    }

    public Supplier(String companyName, String cnpj, String email) {
        this(companyName, cnpj, email, null);
    }

    public void update(String companyName, String cnpj, String email, String phone) {
        validateFields(companyName, cnpj, email);
        this.companyName = companyName.trim();
        this.cnpj = cnpj.trim();
        this.email = email.trim();
        this.phone = phone;
    }

    private void validateFields(String companyName, String cnpj, String email) {
        checkNotNull(companyName, "Razão social não pode ser nula");
        checkArgument(!companyName.isBlank(), "A razão social não pode ficar vazia");

        checkNotNull(cnpj, "O CNPJ não pode ser nulo");
        checkArgument(!cnpj.isBlank(), "O CNPJ não pode ficar em branco");

        checkNotNull(email, "O email não pode ser nulo");
        checkArgument(!email.isBlank(), "O email não pode ser vazio");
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
