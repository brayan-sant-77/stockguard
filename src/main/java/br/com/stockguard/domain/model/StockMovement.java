package br.com.stockguard.domain.model;

import br.com.stockguard.domain.enums.TypeOfMovement;

import java.time.LocalDateTime;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa uma operação de entrada ou saída de produtos.
public class StockMovement {
    private Long id;
    private Product product;
    private TypeOfMovement type;
    private int quantity;
    private LocalDateTime dateTime = LocalDateTime.now();
    private String observation;

    public StockMovement(Product product, TypeOfMovement type, int quantity, String observation) {
        this.product = checkNotNull(product, "O produto não pode ser nulo");

        this.type = checkNotNull(type, "O tipo do produto não pode ser nulo");

        checkArgument(quantity > 0, "A quantidade movimenta precisa ser maior que zero");
        this.quantity = quantity;

        this.observation = observation;
    }

    public StockMovement(Product product, TypeOfMovement type, int quantity) {
        this(product, type, quantity, null);
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public TypeOfMovement getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getObservation() {
        return observation;
    }
}
