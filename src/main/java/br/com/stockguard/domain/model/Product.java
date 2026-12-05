package br.com.stockguard.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa um produto e protege suas próprias regras e invariantes
public class Product {
    private Long id;
    private String name;
    private String description;
    private String code;
    private BigDecimal price;
    private int stockQuantity;
    private int minimumStock;
    private Category category;

    @JsonCreator
    public Product( String name, String description, String code, BigDecimal price, int stockQuantity, int minimumStock, Category category) {

        this.name = checkNotNull(name, "Nome não pode ser nulo");
        checkArgument(!name.isBlank(), "Nome não pode ser vazio");

        this.description = description;

        this.code = checkNotNull(code, "O código do produto é obrigatório");
        checkArgument(!code.isBlank(), "O código não pode ficar em branco");

        this.price = checkNotNull(price, "O preço deve ser informado obrigatoriamente!");
        checkArgument(price.signum() >= 0, "Preço não pode ser negativo: %s", price);

        checkArgument(stockQuantity >= 0, "A quantidade em estoque não pode ser negativo: %s", stockQuantity);
        this.stockQuantity = stockQuantity;

        checkArgument(minimumStock >= 0, "O estoque mínimo não pode ser negativo: %s", minimumStock);
        this.minimumStock = minimumStock;

        this.category = checkNotNull(category, "A categoria do produto não pode ser nula");
    }

    public void addStock(int quantity) {
        checkArgument(quantity > 0, "Não é possível adicionar uma quantidade negativa ou de valor zero!");
        this.stockQuantity += quantity;
    }

    public void removeStock(int quantity) {
        checkArgument(quantity > 0, "Não é possível remover uma quantidade negativa ou de valor zero!");
        checkArgument(quantity <= stockQuantity, "Estoque insuficiente. Disponível: %s, solicitado: %s", stockQuantity, quantity);
        this.stockQuantity -= quantity;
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

    public String getCode() {
        return code;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public Category getCategory() {
        return category;
    }
}
