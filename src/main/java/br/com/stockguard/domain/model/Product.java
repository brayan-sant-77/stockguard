package br.com.stockguard.domain.model;

import br.com.stockguard.domain.enums.StockStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa um produto e protege suas próprias regras e invariantes
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, unique = true, length = 60)
    private String code;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(name = "minimum_stock", nullable = false)
    private int minimumStock;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "product_suppliers",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "supplier_id")
    )
    private Set<Supplier> suppliers = new HashSet<>();

    protected Product() {
    }

    public Product(String name, String description, String code, BigDecimal price,
                   int stockQuantity, int minimumStock, Category category) {
        this(name, description, code, price, stockQuantity, minimumStock, category, Set.of());
    }

    public Product(String name, String description, String code, BigDecimal price,
                   int stockQuantity, int minimumStock, Category category, Set<Supplier> suppliers) {
        validateMutableFields(name, price, minimumStock, category);

        this.code = checkNotNull(code, "O código do produto é obrigatório").trim();
        checkArgument(!this.code.isBlank(), "O código não pode ficar em branco");

        checkArgument(stockQuantity >= 0, "A quantidade em estoque não pode ser negativo: %s", stockQuantity);
        this.stockQuantity = stockQuantity;

        this.name = name.trim();
        this.description = description;
        this.price = price;
        this.minimumStock = minimumStock;
        this.category = category;
        if (suppliers != null) {
            this.suppliers.addAll(suppliers);
        }
    }

    public void updateDetails(String name, String description, BigDecimal price,
                              int minimumStock, Category category, Set<Supplier> suppliers) {
        validateMutableFields(name, price, minimumStock, category);
        this.name = name.trim();
        this.description = description;
        this.price = price;
        this.minimumStock = minimumStock;
        this.category = category;
        this.suppliers.clear();
        if (suppliers != null) {
            this.suppliers.addAll(suppliers);
        }
    }

    private void validateMutableFields(String name, BigDecimal price, int minimumStock, Category category) {
        checkNotNull(name, "Nome não pode ser nulo");
        checkArgument(!name.isBlank(), "Nome não pode ser vazio");

        checkNotNull(price, "O preço deve ser informado obrigatoriamente!");
        checkArgument(price.signum() >= 0, "Preço não pode ser negativo: %s", price);

        checkArgument(minimumStock >= 0, "O estoque mínimo não pode ser negativo: %s", minimumStock);
        checkNotNull(category, "A categoria do produto não pode ser nula");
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

    public void deactivate() {
        this.active = false;
        this.deletedAt = LocalDateTime.now();
    }

    public StockStatus getStockStatus() {
        if (stockQuantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (stockQuantity < minimumStock) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.NORMAL;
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

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public Category getCategory() {
        return category;
    }

    public Set<Supplier> getSuppliers() {
        return Collections.unmodifiableSet(suppliers);
    }
}
