package br.com.stockguard.repository;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class StockMovementRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    private Product persistProduct(String name, String code) {
        Category category = entityManager.persist(new Category("Cat-" + code));
        Product product = new Product(name, null, code, new BigDecimal("10.00"), 50, 10, category);
        return entityManager.persist(product);
    }

    @Test
    void shouldCheckExistenceAndFindByProductOrdered() {
        Product p1 = persistProduct("Arroz", "ARZ-1");
        Product p2 = persistProduct("Feijão", "FEJ-1");

        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.ENTRY, 10, "Entrada 1"));
        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.EXIT, 4, "Saída 1"));
        entityManager.flush();

        assertTrue(stockMovementRepository.existsByProductId(p1.getId()));
        assertFalse(stockMovementRepository.existsByProductId(p2.getId()));

        Page<StockMovement> page = stockMovementRepository.findByProductIdOrderByDateTimeDescIdDesc(
                p1.getId(), PageRequest.of(0, 10));
        assertEquals(2, page.getTotalElements());
        assertEquals(TypeOfMovement.EXIT, page.getContent().get(0).getType());
    }

    @Test
    void shouldAggregateQuantitiesCountsAndTopMovedProductsInPeriod() {
        Product p1 = persistProduct("Arroz", "ARZ-2");
        Product p2 = persistProduct("Macarrão", "MAC-2");

        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.ENTRY, 30, "E1"));
        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.EXIT, 10, "S1"));
        stockMovementRepository.save(new StockMovement(p2, TypeOfMovement.ENTRY, 15, "E2"));
        entityManager.flush();

        LocalDateTime start = LocalDateTime.now().minusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(1);

        assertEquals(45L, stockMovementRepository.sumQuantityByTypeAndPeriod(TypeOfMovement.ENTRY, start, end));
        assertEquals(10L, stockMovementRepository.sumQuantityByTypeAndPeriod(TypeOfMovement.EXIT, start, end));
        assertEquals(2L, stockMovementRepository.countByTypeAndPeriod(TypeOfMovement.ENTRY, start, end));
        assertEquals(1L, stockMovementRepository.countByTypeAndPeriod(TypeOfMovement.EXIT, start, end));

        List<Object[]> top = stockMovementRepository.findTopMovedProductsInPeriod(start, end, PageRequest.of(0, 5));
        assertEquals(2, top.size());
        assertEquals("ARZ-2", top.get(0)[2]);
        assertEquals(40L, ((Number) top.get(0)[4]).longValue());
    }

    @Test
    void shouldFilterWithSpecifications() {
        Product p1 = persistProduct("Café", "CAF-1");
        Product p2 = persistProduct("Açúcar", "ACU-1");

        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.ENTRY, 12, "Entrada café"));
        stockMovementRepository.save(new StockMovement(p1, TypeOfMovement.EXIT, 3, "Saída café"));
        stockMovementRepository.save(new StockMovement(p2, TypeOfMovement.ENTRY, 20, "Entrada açúcar"));
        entityManager.flush();

        Page<StockMovement> filtered = stockMovementRepository.findAll(
                StockMovementSpecifications.withFilters(p1.getId(), TypeOfMovement.EXIT, null, null),
                PageRequest.of(0, 10));

        assertEquals(1, filtered.getTotalElements());
        assertEquals(3, filtered.getContent().get(0).getQuantity());
    }
}
