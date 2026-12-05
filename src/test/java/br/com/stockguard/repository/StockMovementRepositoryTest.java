package br.com.stockguard.repository;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockMovementRepositoryTest {
    private Product product(String code) {
        return new Product("Produto", null, code, BigDecimal.ONE,
                10, 2, new Category("Categoria"));
    }

    @Test
    void shouldSaveAndFindAllMovements() {
        StockMovementRepository repository = new StockMovementRepository();
        StockMovement movement = new StockMovement(
                product("P1"), TypeOfMovement.ENTRY, 5, "Entrada");

        repository.save(movement);

        assertEquals(List.of(movement), repository.findAllMovements());
    }

    @Test
    void findAllShouldReturnImmutableSnapshot() {
        StockMovementRepository repository = new StockMovementRepository();
        repository.save(new StockMovement(product("P1"), TypeOfMovement.ENTRY, 5));
        List<StockMovement> snapshot = repository.findAllMovements();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.clear());
    }

    @Test
    void shouldFindMovementsByProduct() {
        StockMovementRepository repository = new StockMovementRepository();
        Product product = product("P1");
        StockMovement matching = new StockMovement(product, TypeOfMovement.ENTRY, 5);
        repository.save(matching);
        repository.save(new StockMovement(product("P2"), TypeOfMovement.EXIT, 2));

        assertEquals(List.of(matching), repository.findByProduct(product));
    }

    @Test
    void shouldFindMovementsByType() {
        StockMovementRepository repository = new StockMovementRepository();
        Product product = product("P1");
        StockMovement entry = new StockMovement(product, TypeOfMovement.ENTRY, 5);
        repository.save(entry);
        repository.save(new StockMovement(product, TypeOfMovement.EXIT, 2));

        assertEquals(List.of(entry), repository.findByType(TypeOfMovement.ENTRY));
    }

    @Test
    void shouldReturnEmptyListsWhenNothingMatches() {
        StockMovementRepository repository = new StockMovementRepository();

        assertEquals(List.of(), repository.findAllMovements());
        assertEquals(List.of(), repository.findByProduct(product("P1")));
        assertEquals(List.of(), repository.findByType(TypeOfMovement.EXIT));
    }

    @Test
    void shouldRejectNullArguments() {
        StockMovementRepository repository = new StockMovementRepository();

        assertThrows(NullPointerException.class, () -> repository.save(null));
        assertThrows(NullPointerException.class, () -> repository.findByProduct(null));
        assertThrows(NullPointerException.class, () -> repository.findByType(null));
    }
}
