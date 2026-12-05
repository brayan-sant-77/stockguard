package br.com.stockguard.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryTest {
    @Test
    void shouldCreateCategoryWithDescriptionAndGetters() {
        Category category = new Category("Alimentos", "Produtos alimenticios");

        assertNull(category.getId());
        assertEquals("Alimentos", category.getName());
        assertEquals("Produtos alimenticios", category.getDescription());
    }

    @Test
    void shouldCreateCategoryWithOptionalDescription() {
        Category category = new Category("Alimentos");

        assertEquals("Alimentos", category.getName());
        assertNull(category.getDescription());
    }

    @Test
    void shouldRejectInvalidName() {
        assertThrows(NullPointerException.class, () -> new Category(null));
        assertThrows(IllegalArgumentException.class, () -> new Category(""));
        assertThrows(IllegalArgumentException.class, () -> new Category(" "));
    }
}
