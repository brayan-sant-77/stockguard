package br.com.stockguard.domain.model;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkArgument;

import java.math.BigDecimal;

// Representa um item comercializado ou armazenado.
public class Product {
    private Long id;
    private String name;
    private String description;
    private String code;
    private BigDecimal price;
    private int stockQuantity;
    private int minimumStock;
    private Category category;

    public Product(String name, String description, String code,
                   BigDecimal price, int stockQuantity, int minimumStock, Category category) {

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
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade à ser adicionada não pode ser negativa ou igual à zero");
        }
        this.stockQuantity += quantity;
    }

    public void removeStock(int quantity){
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade à ser removida não pode ser negativa ou igual à zero");
        }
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
