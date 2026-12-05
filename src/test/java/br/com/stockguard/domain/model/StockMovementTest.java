package br.com.stockguard.domain.model;

import br.com.stockguard.domain.enums.TypeOfMovement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockMovementTest {
    private Product product() {
        return new Product("Arroz", null, "ARZ001", BigDecimal.ONE,
                10, 2, new Category("Alimentos"));
    }

    @Test
    void shouldCreateMovementWithObservationAndGetters() {
        LocalDateTime before = LocalDateTime.now();
        StockMovement movement = new StockMovement(
                product(), TypeOfMovement.ENTRY, 5, "Reposicao");
        LocalDateTime after = LocalDateTime.now();

        assertNull(movement.getId());
        assertEquals(product().getCode(), movement.getProduct().getCode());
        assertEquals(TypeOfMovement.ENTRY, movement.getType());
        assertEquals(5, movement.getQuantity());
        assertEquals("Reposicao", movement.getObservation());
        assertNotNull(movement.getDateTime());
        assertTrue(!movement.getDateTime().isBefore(before));
        assertTrue(!movement.getDateTime().isAfter(after));
    }

    @Test
    void shouldCreateMovementWithOptionalObservation() {
        StockMovement movement = new StockMovement(product(), TypeOfMovement.EXIT, 3);

        assertEquals(TypeOfMovement.EXIT, movement.getType());
        assertEquals(3, movement.getQuantity());
        assertNull(movement.getObservation());
    }

    @Test
    void shouldRejectNullProductAndType() {
        assertThrows(NullPointerException.class,
                () -> new StockMovement(null, TypeOfMovement.ENTRY, 1));
        assertThrows(NullPointerException.class,
                () -> new StockMovement(product(), null, 1));
    }

    @Test
    void shouldRejectNonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> new StockMovement(product(), TypeOfMovement.ENTRY, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new StockMovement(product(), TypeOfMovement.EXIT, -1));
    }
}
