package br.com.stockguard.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa a classificação de um produto.
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    protected Category() {
    }

    public Category(String name, String description) {
        validateName(name);
        this.name = name.trim();
        this.description = description; // pode ser null, é opcional
    }

    // delega o construtor anterior
    public Category(String name) {
        this(name, null);
    }

    public void update(String name, String description) {
        validateName(name);
        this.name = name.trim();
        this.description = description;
    }

    private void validateName(String name) {
        checkNotNull(name, "Nome obrigatório");
        checkArgument(!name.isBlank(), "O nome da categoria não pode ficar vazio");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
