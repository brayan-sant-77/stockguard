package br.com.stockguard.service;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.Supplier;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.dto.request.ProductUpdateRequest;
import br.com.stockguard.dto.response.ProductResponse;
import br.com.stockguard.exception.BusinessRuleException;
import br.com.stockguard.exception.CategoryNotFoundException;
import br.com.stockguard.exception.DuplicateProductCodeException;
import br.com.stockguard.exception.ProductNotFoundException;
import br.com.stockguard.mapper.CategoryMapper;
import br.com.stockguard.mapper.ProductMapper;
import br.com.stockguard.mapper.SupplierMapper;
import br.com.stockguard.repository.CategoryRepository;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.StockMovementRepository;
import br.com.stockguard.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        ProductMapper mapper = new ProductMapper(new CategoryMapper(), new SupplierMapper());
        productService = new ProductService(
                productRepository, categoryRepository, supplierRepository, stockMovementRepository, mapper);
    }

    @Test
    void shouldRegisterProductAndRejectDuplicateOrMissingCategory() {
        Category category = new Category("Alimentos");
        ReflectionTestUtils.setField(category, "id", 1L);
        Supplier supplier = new Supplier("Forn A", "11222333000181", "a@forn.com");
        ReflectionTestUtils.setField(supplier, "id", 10L);

        ProductRequest request = new ProductRequest(
                "Arroz 5kg", "Tipo 1", "ARZ-001", new BigDecimal("25.90"), 100, 20, 1L, Set.of(10L));

        when(productRepository.existsByCodeIgnoreCase("ARZ-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(10L)).thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 5L);
            return p;
        });

        ProductResponse response = productService.registerProduct(request);
        assertEquals(5L, response.id());
        assertEquals("ARZ-001", response.code());
        assertEquals(1, response.suppliers().size());

        when(productRepository.existsByCodeIgnoreCase("ARZ-001")).thenReturn(true);
        assertThrows(DuplicateProductCodeException.class, () -> productService.registerProduct(request));

        when(productRepository.existsByCodeIgnoreCase("NEW-001")).thenReturn(false);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () -> productService.registerProduct(
                new ProductRequest("Feijão", null, "NEW-001", BigDecimal.TEN, 10, 2, 99L, null)));
    }

    @Test
    void shouldUpdateActiveProductAndRejectInactive() {
        Category category = new Category("Alimentos");
        ReflectionTestUtils.setField(category, "id", 1L);
        Product product = new Product("Arroz", null, "ARZ-001", BigDecimal.TEN, 10, 5, category);
        ReflectionTestUtils.setField(product, "id", 1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(product)).thenReturn(product);

        ProductResponse updated = productService.update(1L,
                new ProductUpdateRequest("Arroz Integral", "Orgânico", new BigDecimal("12.00"), 8, 1L, null));
        assertEquals("Arroz Integral", updated.name());

        product.deactivate();
        assertThrows(BusinessRuleException.class, () -> productService.update(1L,
                new ProductUpdateRequest("Arroz", null, BigDecimal.TEN, 5, 1L, null)));
    }

    @Test
    void shouldSoftDeleteWhenMovementsExistAndHardDeleteOtherwise() {
        Category category = new Category("Alimentos");
        ReflectionTestUtils.setField(category, "id", 1L);
        Product withHistory = new Product("Arroz", null, "ARZ-001", BigDecimal.TEN, 10, 5, category);
        ReflectionTestUtils.setField(withHistory, "id", 1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(withHistory));
        when(stockMovementRepository.existsByProductId(1L)).thenReturn(true);

        productService.delete(1L);
        assertFalse(withHistory.isActive());
        assertNotNull(withHistory.getDeletedAt());
        verify(productRepository).save(withHistory);
        verify(productRepository, never()).delete(withHistory);

        Product withoutHistory = new Product("Feijão", null, "FEJ-001", BigDecimal.TEN, 10, 5, category);
        ReflectionTestUtils.setField(withoutHistory, "id", 2L);
        when(productRepository.findById(2L)).thenReturn(Optional.of(withoutHistory));
        when(stockMovementRepository.existsByProductId(2L)).thenReturn(false);

        productService.delete(2L);
        verify(productRepository).delete(withoutHistory);

        when(productRepository.findByCodeIgnoreCase("MISSING")).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> productService.findByCode("MISSING"));
    }
}
