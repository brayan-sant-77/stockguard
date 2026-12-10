package br.com.stockguard.service;

import br.com.stockguard.domain.enums.StockStatus;
import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.dto.response.CategoryProductCountResponse;
import br.com.stockguard.dto.response.MovementReportResponse;
import br.com.stockguard.dto.response.ProductMovementVolumeResponse;
import br.com.stockguard.dto.response.StockAlertResponse;
import br.com.stockguard.dto.response.StockSummaryResponse;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.StockMovementRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ReportService(ProductRepository productRepository,
                         StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional(readOnly = true)
    public List<StockAlertResponse> getStockAlerts(StockStatus statusFilter) {
        return productRepository.findAlertProducts().stream()
                .map(this::toStockAlert)
                .filter(alert -> statusFilter == null || alert.status() == statusFilter)
                .toList();
    }

    @Transactional(readOnly = true)
    public StockSummaryResponse getStockSummary() {
        long totalProducts = productRepository.countByActiveTrue();
        long outOfStock = productRepository.countByActiveTrueAndStockQuantity(0);
        long lowStock = productRepository.countLowStockActiveProducts();

        List<CategoryProductCountResponse> byCategory = productRepository.countActiveProductsByCategory().stream()
                .map(row -> new CategoryProductCountResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();

        return new StockSummaryResponse(totalProducts, lowStock, outOfStock, byCategory);
    }

    @Transactional(readOnly = true)
    public MovementReportResponse getMovementReport(LocalDateTime startDate,
                                                    LocalDateTime endDate,
                                                    int topLimit) {
        LocalDateTime effectiveEnd = endDate != null ? endDate : LocalDateTime.now();
        LocalDateTime effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(30);

        if (effectiveStart.isAfter(effectiveEnd)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
        if (topLimit <= 0) {
            throw new IllegalArgumentException("O limite de produtos mais movimentados deve ser maior que zero.");
        }

        long totalEntriesQty = stockMovementRepository.sumQuantityByTypeAndPeriod(
                TypeOfMovement.ENTRY, effectiveStart, effectiveEnd);
        long totalExitsQty = stockMovementRepository.sumQuantityByTypeAndPeriod(
                TypeOfMovement.EXIT, effectiveStart, effectiveEnd);
        long entriesCount = stockMovementRepository.countByTypeAndPeriod(
                TypeOfMovement.ENTRY, effectiveStart, effectiveEnd);
        long exitsCount = stockMovementRepository.countByTypeAndPeriod(
                TypeOfMovement.EXIT, effectiveStart, effectiveEnd);

        List<ProductMovementVolumeResponse> topMovedProducts = stockMovementRepository
                .findTopMovedProductsInPeriod(effectiveStart, effectiveEnd, PageRequest.of(0, topLimit))
                .stream()
                .map(row -> new ProductMovementVolumeResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (String) row[2],
                        ((Number) row[3]).longValue(),
                        ((Number) row[4]).longValue()
                ))
                .toList();

        return new MovementReportResponse(
                effectiveStart,
                effectiveEnd,
                totalEntriesQty,
                totalExitsQty,
                entriesCount,
                exitsCount,
                topMovedProducts
        );
    }

    private StockAlertResponse toStockAlert(Product product) {
        return new StockAlertResponse(
                product.getId(),
                product.getName(),
                product.getCode(),
                product.getCategory().getName(),
                product.getStockQuantity(),
                product.getMinimumStock(),
                product.getStockStatus()
        );
    }
}
