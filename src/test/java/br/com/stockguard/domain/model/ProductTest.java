package br.com.stockguard.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

class ProductTest {

    @Test
    void shouldCreateProductSuccessfully(){
        Category category = new Category("Japão");
        Product product = new Product(
                "Arroz 5kg",
                "Arroz tipo 1",
                "ARZ001",
                new BigDecimal("25.90"),
                100,
                20,
                category);

        assertEquals("Arroz 5kg", product.getName());
        assertEquals("Arroz tipo 1", product.getDescription());
        assertEquals("ARZ001", product.getCode());
        assertEquals(new BigDecimal("25.90"), product.getPrice());
        assertEquals(100, product.getStockQuantity());
        assertEquals(20, product.getMinimumStock());
        assertEquals(category, product.getCategory());
    }

    @Test
    void shouldThrowExceptionWhenProductNameIsNull() {
        Category category = new Category("Alimentos");

        assertThrows(NullPointerException.class, () ->
                new Product(
                        null,
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("25.90"),
                        100,
                        20,
                        category
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenProductNameIsEmpty() {
        Category category = new Category("Alimentos");

        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        "",
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("25.90"),
                        100,
                        20,
                        category
                        )
                );
    }


    @Test
    void shouldThrowExceptionWhenProductCodeIsNull() {
        Category category = new Category("Alimentos");

        assertThrows(NullPointerException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        null,
                        new BigDecimal("25.90"),
                        100,
                        20,
                        category
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenProductCodeIsEmpty() {
        Category category = new Category("Alimentos");

        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "",
                        new BigDecimal("25.90"),
                        100,
                        20,
                        category
                )
        );
    }

    // 7
    @Test
    void shouldThrowExceptionWhenProductPriceIsNegative() {
        Category category = new Category("Alimentos");

        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("-10.00"),
                        100,
                        20,
                        category
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenProductPriceIsNull() {
        Category category = new Category("Alimentos");

        assertThrows(NullPointerException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "ARZ001",
                        null,
                        100,
                        20,
                        category
                )
        );
    }

    // 8
    @Test
    void shouldThrowExceptionWhenInitialStockIsNegative() {
        Category category = new Category("Alimentos");

        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("25.90"),
                        -10,
                        20,
                        category
                )
        );
    }

    // 9
    @Test
    void shouldThrowExceptionWhenMinimumStockIsNegative() {
        Category category = new Category("Alimentos");

        assertThrows(IllegalArgumentException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("25.90"),
                        100,
                        -20,
                        category
                )
        );
    }

    // 10
    @Test
    void shouldThrowExceptionWhenCategoryIsNull() {

        assertThrows(NullPointerException.class, () ->
                new Product(
                        "Arroz",
                        "Arroz tipo 1",
                        "ARZ001",
                        new BigDecimal("25.90"),
                        10,
                        20,
                        null
                )
        );
    }
}