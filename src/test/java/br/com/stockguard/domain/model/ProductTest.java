package br.com.stockguard.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

class ProductTest {
    private Category category() {
        return new Category("Alimentos");
    }

    private Product product(int stockQuantity) {
        return new Product("Arroz", "Arroz tipo 1", "ARZ001",
                new BigDecimal("25.90"), stockQuantity, 20, category());
    }

    @Test
    void shouldCreateProductSuccessfully() {
        Product product = product(100);

        assertNull(product.getId());
        assertEquals("Arroz", product.getName());
        assertEquals("Arroz tipo 1", product.getDescription());
        assertEquals("ARZ001", product.getCode());
        assertEquals(new BigDecimal("25.90"), product.getPrice());
        assertEquals(100, product.getStockQuantity());
        assertEquals(20, product.getMinimumStock());
        assertEquals(category().getName(), product.getCategory().getName());
    }

    @Test
    void shouldAllowZeroValuesAndOptionalDescription() {
        Product product = new Product("Arroz", null, "ARZ001",
                BigDecimal.ZERO, 0, 0, category());

        assertNull(product.getDescription());
        assertEquals(BigDecimal.ZERO, product.getPrice());
        assertEquals(0, product.getStockQuantity());
        assertEquals(0, product.getMinimumStock());
    }

    @Test
    void shouldRejectInvalidRequiredConstructorValues() {
        assertThrows(NullPointerException.class,
                () -> new Product(null, null, "ARZ001", BigDecimal.ONE, 10, 5, category()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(" ", null, "ARZ001", BigDecimal.ONE, 10, 5, category()));
        assertThrows(NullPointerException.class,
                () -> new Product("Arroz", null, null, BigDecimal.ONE, 10, 5, category()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Arroz", null, " ", BigDecimal.ONE, 10, 5, category()));
        assertThrows(NullPointerException.class,
                () -> new Product("Arroz", null, "ARZ001", null, 10, 5, category()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Arroz", null, "ARZ001", new BigDecimal("-0.01"), 10, 5, category()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Arroz", null, "ARZ001", BigDecimal.ONE, -1, 5, category()));
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Arroz", null, "ARZ001", BigDecimal.ONE, 10, -1, category()));
        assertThrows(NullPointerException.class,
                () -> new Product("Arroz", null, "ARZ001", BigDecimal.ONE, 10, 5, null));
    }

    @Test
    void shouldAddStock() {
        Product product = product(10);

        product.addStock(50);

        assertEquals(60, product.getStockQuantity());
    }

    @Test
    void shouldRejectNonPositiveAddStockQuantity() {
        Product product = product(10);

        assertThrows(IllegalArgumentException.class, () -> product.addStock(0));
        assertThrows(IllegalArgumentException.class, () -> product.addStock(-1));
        assertEquals(10, product.getStockQuantity());
    }

    @Test
    void shouldRemoveStock() {
        Product product = product(10);

        product.removeStock(10);

        assertEquals(0, product.getStockQuantity());
    }

    @Test
    void shouldRejectNonPositiveOrInsufficientRemoveStockQuantity() {
        Product product = product(10);

        assertThrows(IllegalArgumentException.class, () -> product.removeStock(0));
        assertThrows(IllegalArgumentException.class, () -> product.removeStock(-1));
        assertThrows(IllegalArgumentException.class, () -> product.removeStock(11));
        assertEquals(10, product.getStockQuantity());
    }
}