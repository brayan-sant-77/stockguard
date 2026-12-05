package br.com.stockguard.service;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import br.com.stockguard.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockServiceTest {
    private Product product(int stock) {
        return new Product("Arroz", null, "ARZ001", BigDecimal.ONE,
                stock, 2, new Category("Alimentos"));
    }

    @Test
    void shouldRejectNullRepositoryAndProduct() {
        assertThrows(NullPointerException.class, () -> new StockService(null));

        StockService service = new StockService(new StockMovementRepository());
        assertThrows(NullPointerException.class,
                () -> service.registerEntry(null, 1, "Entrada"));
        assertThrows(NullPointerException.class,
                () -> service.registerExit(null, 1, "Saida"));
    }

    @Test
    void shouldRegisterEntryAndUpdateStock() {
        StockMovementRepository repository = new StockMovementRepository();
        StockService service = new StockService(repository);
        Product product = product(10);

        StockMovement movement = service.registerEntry(product, 5, "Reposicao");

        assertEquals(15, product.getStockQuantity());
        assertEquals(TypeOfMovement.ENTRY, movement.getType());
        assertEquals(5, movement.getQuantity());
        assertEquals(product, movement.getProduct());
        assertEquals("Reposicao", movement.getObservation());
        assertEquals(1, repository.findAllMovements().size());
    }

    @Test
    void shouldRejectInvalidEntryWithoutChangingStock() {
        StockMovementRepository repository = new StockMovementRepository();
        StockService service = new StockService(repository);
        Product product = product(10);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerEntry(product, 0, "Entrada"));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerEntry(product, -1, "Entrada"));
        assertEquals(10, product.getStockQuantity());
        assertEquals(0, repository.findAllMovements().size());
    }

    @Test
    void shouldRegisterExitAndUpdateStock() {
        StockMovementRepository repository = new StockMovementRepository();
        StockService service = new StockService(repository);
        Product product = product(10);

        StockMovement movement = service.registerExit(product, 4, "Venda");

        assertEquals(6, product.getStockQuantity());
        assertEquals(TypeOfMovement.EXIT, movement.getType());
        assertEquals(4, movement.getQuantity());
        assertEquals(product, movement.getProduct());
        assertEquals("Venda", movement.getObservation());
        assertEquals(1, repository.findAllMovements().size());
    }

    @Test
    void shouldRejectInvalidExitWithoutChangingStockOrSavingMovement() {
        StockMovementRepository repository = new StockMovementRepository();
        StockService service = new StockService(repository);
        Product product = product(10);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerExit(product, 0, "Venda"));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerExit(product, -1, "Venda"));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerExit(product, 11, "Venda"));
        assertEquals(10, product.getStockQuantity());
        assertEquals(0, repository.findAllMovements().size());
    }
}
