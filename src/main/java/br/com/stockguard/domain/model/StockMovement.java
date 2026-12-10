package br.com.stockguard.domain.model;

import br.com.stockguard.domain.enums.TypeOfMovement;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

// Representa uma operação de entrada ou saída de produtos.
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeOfMovement type;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String observation;

    @Column(nullable = false)
    private boolean reversed = false;

    @Column(name = "corrected_movement_id")
    private Long correctedMovementId;

    protected StockMovement() {
    }

    public StockMovement(Product product, TypeOfMovement type, int quantity, String observation) {
        this(product, type, quantity, observation, null);
    }

    public StockMovement(Product product, TypeOfMovement type, int quantity) {
        this(product, type, quantity, null, null);
    }

    public StockMovement(Product product, TypeOfMovement type, int quantity,
                         String observation, Long correctedMovementId) {
        this.product = checkNotNull(product, "O produto não pode ser nulo");
        this.type = checkNotNull(type, "O tipo da movimentação não pode ser nulo");
        checkArgument(quantity > 0, "A quantidade movimentada precisa ser maior que zero");
        this.quantity = quantity;
        this.observation = observation;
        this.correctedMovementId = correctedMovementId;
    }

    public void markAsReversed() {
        this.reversed = true;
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

    public boolean isReversed() {
        return reversed;
    }

    public Long getCorrectedMovementId() {
        return correctedMovementId;
    }
}
