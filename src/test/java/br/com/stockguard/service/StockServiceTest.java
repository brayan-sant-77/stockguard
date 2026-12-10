package br.com.stockguard.service;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.StockMovement;
import br.com.stockguard.dto.request.StockEntryRequest;
import br.com.stockguard.dto.request.StockExitRequest;
import br.com.stockguard.dto.request.StockMovementCorrectionRequest;
import br.com.stockguard.dto.response.StockMovementResponse;
import br.com.stockguard.exception.BusinessRuleException;
import br.com.stockguard.exception.InsufficientStockException;
import br.com.stockguard.exception.ProductNotFoundException;
import br.com.stockguard.exception.StockMovementNotFoundException;
import br.com.stockguard.mapper.StockMovementMapper;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    private StockService stockService;

    @BeforeEach
    void setUp() {
        stockService = new StockService(stockMovementRepository, productRepository, new StockMovementMapper());
    }

    private Product product(Long id, int stock, boolean active) {
        Category category = new Category("Alimentos");
        ReflectionTestUtils.setField(category, "id", 1L);
        Product product = new Product("Arroz", null, "ARZ001", BigDecimal.TEN, stock, 5, category);
        ReflectionTestUtils.setField(product, "id", id);
        if (!active) {
            product.deactivate();
        }
        return product;
    }

    @Test
    void shouldRegisterEntryAndUpdateStock() {
        Product product = product(1L, 10, true);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> {
            StockMovement m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "id", 100L);
            return m;
        });

        StockMovementResponse response = stockService.registerEntry(new StockEntryRequest(1L, 5, "Reposição"));

        assertEquals(15, product.getStockQuantity());
        assertEquals(100L, response.id());
        assertEquals(TypeOfMovement.ENTRY, response.type());
        assertEquals(5, response.quantity());
        assertEquals("Reposição", response.observation());
        verify(productRepository).save(product);
    }

    @Test
    void shouldRejectMovementForMissingOrInactiveProduct() {
        when(productRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class,
                () -> stockService.registerEntry(new StockEntryRequest(99L, 5, "Entrada")));

        Product inactive = product(2L, 10, false);
        when(productRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(inactive));
        assertThrows(BusinessRuleException.class,
                () -> stockService.registerExit(new StockExitRequest(2L, 2, "Saída")));
    }

    @Test
    void shouldRegisterExitAndRejectInsufficientStock() {
        Product product = product(1L, 10, true);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> {
            StockMovement m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "id", 101L);
            return m;
        });

        StockMovementResponse response = stockService.registerExit(new StockExitRequest(1L, 4, "Venda"));

        assertEquals(6, product.getStockQuantity());
        assertEquals(TypeOfMovement.EXIT, response.type());
        assertEquals(4, response.quantity());

        assertThrows(InsufficientStockException.class,
                () -> stockService.registerExit(new StockExitRequest(1L, 7, "Venda grande")));
        assertEquals(6, product.getStockQuantity());
    }

    @Test
    void shouldReverseEntryAndExitMovements() {
        Product product = product(1L, 20, true);
        StockMovement originalEntry = new StockMovement(product, TypeOfMovement.ENTRY, 5, "Entrada errada");
        ReflectionTestUtils.setField(originalEntry, "id", 10L);

        when(stockMovementRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(originalEntry));
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> {
            StockMovement m = inv.getArgument(0);
            if (m.getId() == null) {
                ReflectionTestUtils.setField(m, "id", 11L);
            }
            return m;
        });

        StockMovementResponse reversal = stockService.reverseMovement(
                10L, new StockMovementCorrectionRequest("Duplicidade"));

        assertTrue(originalEntry.isReversed());
        assertEquals(15, product.getStockQuantity());
        assertEquals(TypeOfMovement.EXIT, reversal.type());
        assertEquals(5, reversal.quantity());
        assertEquals(10L, reversal.correctedMovementId());
        assertTrue(reversal.observation().contains("Duplicidade"));
    }

    @Test
    void shouldRejectInvalidReversals() {
        when(stockMovementRepository.findByIdForUpdate(999L)).thenReturn(Optional.empty());
        assertThrows(StockMovementNotFoundException.class,
                () -> stockService.reverseMovement(999L, new StockMovementCorrectionRequest("Motivo")));

        Product product = product(1L, 3, true);
        StockMovement alreadyReversed = new StockMovement(product, TypeOfMovement.ENTRY, 5, "Entrada");
        ReflectionTestUtils.setField(alreadyReversed, "id", 1L);
        alreadyReversed.markAsReversed();
        when(stockMovementRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(alreadyReversed));
        assertThrows(BusinessRuleException.class,
                () -> stockService.reverseMovement(1L, new StockMovementCorrectionRequest("Motivo")));

        StockMovement isReversal = new StockMovement(product, TypeOfMovement.EXIT, 2, "Estorno", 1L);
        ReflectionTestUtils.setField(isReversal, "id", 2L);
        when(stockMovementRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(isReversal));
        assertThrows(BusinessRuleException.class,
                () -> stockService.reverseMovement(2L, new StockMovementCorrectionRequest("Motivo")));

        StockMovement bigEntry = new StockMovement(product, TypeOfMovement.ENTRY, 10, "Entrada");
        ReflectionTestUtils.setField(bigEntry, "id", 3L);
        when(stockMovementRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(bigEntry));
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        assertThrows(InsufficientStockException.class,
                () -> stockService.reverseMovement(3L, new StockMovementCorrectionRequest("Motivo")));
    }

    @Test
    void shouldFindMovementsWithDefaultSortAndByProductId() {
        Product product = product(1L, 10, true);
        StockMovement movement = new StockMovement(product, TypeOfMovement.ENTRY, 10, "Inicial");
        ReflectionTestUtils.setField(movement, "id", 5L);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenAnswer(inv -> {
                    Pageable p = inv.getArgument(1);
                    assertEquals(Sort.by(Sort.Direction.DESC, "dateTime", "id"), p.getSort());
                    return new PageImpl<>(List.of(movement));
                });

        Page<StockMovementResponse> page = stockService.findAll(1L, null, null, null, PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        assertNotNull(page.getContent().get(0));

        when(productRepository.existsById(99L)).thenReturn(false);
        assertThrows(ProductNotFoundException.class,
                () -> stockService.findByProductId(99L, PageRequest.of(0, 10)));
    }
}
