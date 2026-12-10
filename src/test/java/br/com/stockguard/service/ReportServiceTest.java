package br.com.stockguard.service;

import br.com.stockguard.domain.enums.StockStatus;
import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.dto.response.MovementReportResponse;
import br.com.stockguard.dto.response.StockAlertResponse;
import br.com.stockguard.dto.response.StockSummaryResponse;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(productRepository, stockMovementRepository);
    }

    @Test
    void shouldReturnFilteredStockAlertsAndSummary() {
        Category cat = new Category("Alimentos");
        Product out = new Product("Feijão", null, "FEJ-1", BigDecimal.TEN, 0, 10, cat);
        ReflectionTestUtils.setField(out, "id", 1L);
        Product low = new Product("Arroz", null, "ARZ-1", BigDecimal.TEN, 3, 10, cat);
        ReflectionTestUtils.setField(low, "id", 2L);

        when(productRepository.findAlertProducts()).thenReturn(List.of(out, low));

        List<StockAlertResponse> allAlerts = reportService.getStockAlerts(null);
        assertEquals(2, allAlerts.size());

        List<StockAlertResponse> onlyOut = reportService.getStockAlerts(StockStatus.OUT_OF_STOCK);
        assertEquals(1, onlyOut.size());
        assertEquals("FEJ-1", onlyOut.get(0).productCode());

        when(productRepository.countByActiveTrue()).thenReturn(10L);
        when(productRepository.countLowStockActiveProducts()).thenReturn(2L);
        when(productRepository.countByActiveTrueAndStockQuantity(0)).thenReturn(1L);
        when(productRepository.countActiveProductsByCategory())
                .thenReturn(List.<Object[]>of(new Object[]{1L, "Alimentos", 10L}));

        StockSummaryResponse summary = reportService.getStockSummary();
        assertEquals(10L, summary.totalProducts());
        assertEquals(2L, summary.lowStockProductsCount());
        assertEquals(1L, summary.outOfStockProductsCount());
        assertEquals(1, summary.productsByCategory().size());
    }

    @Test
    void shouldGenerateMovementReportAndValidateParameters() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 31, 23, 59);

        when(stockMovementRepository.sumQuantityByTypeAndPeriod(TypeOfMovement.ENTRY, start, end)).thenReturn(120L);
        when(stockMovementRepository.sumQuantityByTypeAndPeriod(TypeOfMovement.EXIT, start, end)).thenReturn(45L);
        when(stockMovementRepository.countByTypeAndPeriod(TypeOfMovement.ENTRY, start, end)).thenReturn(4L);
        when(stockMovementRepository.countByTypeAndPeriod(TypeOfMovement.EXIT, start, end)).thenReturn(3L);
        when(stockMovementRepository.findTopMovedProductsInPeriod(eq(start), eq(end), eq(PageRequest.of(0, 5))))
                .thenReturn(List.<Object[]>of(new Object[]{1L, "Arroz", "ARZ-1", 5L, 100L}));

        MovementReportResponse report = reportService.getMovementReport(start, end, 5);
        assertEquals(120L, report.totalEntriesQuantity());
        assertEquals(45L, report.totalExitsQuantity());
        assertEquals(1, report.topMovedProducts().size());

        assertThrows(IllegalArgumentException.class,
                () -> reportService.getMovementReport(end, start, 5));
        assertThrows(IllegalArgumentException.class,
                () -> reportService.getMovementReport(start, end, 0));
    }
}
