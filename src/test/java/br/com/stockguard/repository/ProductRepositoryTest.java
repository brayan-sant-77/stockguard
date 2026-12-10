package br.com.stockguard.repository;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldFindAlertProductsAndAggregateCounts() {
        Category food = entityManager.persist(new Category("Alimentos"));
        Category drinks = entityManager.persist(new Category("Bebidas"));

        Product normal = entityManager.persist(new Product(
                "Arroz", null, "ARZ-1", new BigDecimal("20.00"), 30, 10, food));
        Product low = entityManager.persist(new Product(
                "Feijão", null, "FEJ-1", new BigDecimal("10.00"), 5, 10, food));
        Product out = entityManager.persist(new Product(
                "Suco", null, "SUC-1", new BigDecimal("8.00"), 0, 10, drinks));
        Product inactiveOut = new Product(
                "Inativo", null, "INA-1", new BigDecimal("5.00"), 0, 10, drinks);
        inactiveOut.deactivate();
        entityManager.persist(inactiveOut);
        entityManager.flush();

        assertEquals(3L, productRepository.countByActiveTrue());
        assertEquals(1L, productRepository.countByActiveTrueAndStockQuantity(0));
        assertEquals(1L, productRepository.countLowStockActiveProducts());

        List<Product> alerts = productRepository.findAlertProducts();
        assertEquals(2, alerts.size());
        assertEquals("SUC-1", alerts.get(0).getCode());
        assertEquals("FEJ-1", alerts.get(1).getCode());

        List<Object[]> byCategory = productRepository.countActiveProductsByCategory();
        assertEquals(2, byCategory.size());
        assertEquals("Alimentos", byCategory.get(0)[1]);
        assertEquals(2L, ((Number) byCategory.get(0)[2]).longValue());
        assertEquals("Bebidas", byCategory.get(1)[1]);
        assertEquals(1L, ((Number) byCategory.get(1)[2]).longValue());
        assertTrue(normal.isActive());
        assertTrue(low.getStockQuantity() < low.getMinimumStock());
        assertEquals(0, out.getStockQuantity());
    }

    @Test
    void shouldFilterProductsWithSpecifications() {
        Category cat = entityManager.persist(new Category("Limpeza"));
        Supplier sup = entityManager.persist(new Supplier("Fornecedor A", "11222333000181", "a@forn.com"));

        Product activeMatch = entityManager.persist(new Product(
                "Detergente Neutro", null, "DET-100", new BigDecimal("4.50"), 15, 5, cat, Set.of(sup)));
        Product inactive = new Product(
                "Detergente Antigo", null, "DET-001", new BigDecimal("3.00"), 0, 5, cat, Set.of(sup));
        inactive.deactivate();
        entityManager.persist(inactive);
        entityManager.flush();

        Page<Product> activeOnly = productRepository.findAll(
                ProductSpecifications.withFilters("detergente", null, cat.getId(), sup.getId(),
                        new BigDecimal("4.00"), new BigDecimal("5.00"), false),
                PageRequest.of(0, 10));

        assertEquals(1, activeOnly.getTotalElements());
        assertEquals(activeMatch.getCode(), activeOnly.getContent().get(0).getCode());

        Page<Product> withInactive = productRepository.findAll(
                ProductSpecifications.withFilters("detergente", null, null, null, null, null, true),
                PageRequest.of(0, 10));

        assertEquals(2, withInactive.getTotalElements());
    }
}
