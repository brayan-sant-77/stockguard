package br.com.stockguard.service;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import br.com.stockguard.repository.StockMovementRepository;

import static com.google.common.base.Preconditions.checkNotNull;


public class StockService {
    private final StockMovementRepository repository;

    public StockService(StockMovementRepository repository) {
        checkNotNull(repository, "O repositório não pode ser nulo");
        this.repository = repository;

    }

    public StockMovement registerEntry(Product product, int quantity, String observation) {
        checkNotNull(product, "O produto não pode ser nulo");
        product.addStock(quantity);
        StockMovement movement = new StockMovement(product, TypeOfMovement.ENTRY, quantity, observation);
        repository.save(movement);
        return movement;
    }

    public StockMovement registerExit(Product product, int quantity, String observation) {
        checkNotNull(product, "O produto não pode ser nulo");
        product.removeStock(quantity);
        StockMovement movement = new StockMovement(product, TypeOfMovement.EXIT, quantity, observation);
        repository.save(movement);
        return movement;
    }
}
