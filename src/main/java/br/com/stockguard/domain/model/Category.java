package br.com.stockguard.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa a classificação de um produto.
public class Category {
    private Long id;
    private String name;
    private String description;

    @JsonCreator
    public Category(@JsonProperty("name") String name,
                    @JsonProperty("description") String description) {

        this.name = checkNotNull(name, "Nome obrigatório");
        checkArgument(!name.isBlank(), "O nome da categoria não pode ficar vazio");
        this.description = description; // pode ser null, é opcional
    }

    // delega o construtor anterior
    public Category(String name) {
        this(name, null);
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
