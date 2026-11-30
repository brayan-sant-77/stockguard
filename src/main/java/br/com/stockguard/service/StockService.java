package br.com.stockguard.service;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;


public class StockService {

    public StockMovement registerEntry(Product product, int quantity, String observation) {
        checkNotNull(product, "O produto não pode ser nulo");
        product.addStock(quantity);
        return new StockMovement(product, TypeOfMovement.ENTRY, quantity, observation);
    }

    public StockMovement registerExit(Product product, int quantity, String observation) {
        checkNotNull(product, "O produto não pode ser nulo");
        product.removeStock(quantity);
        return new StockMovement(product, TypeOfMovement.EXIT, quantity, observation);
    }
}
