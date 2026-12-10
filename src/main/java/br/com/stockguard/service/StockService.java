package br.com.stockguard.service;

import br.com.stockguard.domain.enums.TypeOfMovement;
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
import br.com.stockguard.repository.StockMovementSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class StockService {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "dateTime", "id");

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

    public StockService(StockMovementRepository stockMovementRepository,
                        ProductRepository productRepository,
                        StockMovementMapper stockMovementMapper) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.stockMovementMapper = stockMovementMapper;
    }

    @Transactional
    public StockMovementResponse registerEntry(StockEntryRequest request) {
        Product product = findActiveProduct(request.productId());
        product.addStock(request.quantity());
        productRepository.save(product);

        StockMovement movement = new StockMovement(
                product, TypeOfMovement.ENTRY, request.quantity(), request.observation());
        StockMovement saved = stockMovementRepository.save(movement);
        return stockMovementMapper.toResponse(saved);
    }

    @Transactional
    public StockMovementResponse registerExit(StockExitRequest request) {
        Product product = findActiveProduct(request.productId());
        if (request.quantity() > product.getStockQuantity()) {
            throw new InsufficientStockException(product.getStockQuantity(), request.quantity());
        }
        product.removeStock(request.quantity());
        productRepository.save(product);

        StockMovement movement = new StockMovement(
                product, TypeOfMovement.EXIT, request.quantity(), request.observation());
        StockMovement saved = stockMovementRepository.save(movement);
        return stockMovementMapper.toResponse(saved);
    }

    @Transactional
    public StockMovementResponse reverseMovement(Long movementId, StockMovementCorrectionRequest request) {
        StockMovement original = stockMovementRepository.findByIdForUpdate(movementId)
                .orElseThrow(() -> new StockMovementNotFoundException(movementId));

        if (original.isReversed()) {
            throw new BusinessRuleException("A movimentação " + movementId + " já foi estornada.");
        }
        if (original.getCorrectedMovementId() != null) {
            throw new BusinessRuleException("Não é possível estornar uma movimentação que já é um estorno.");
        }

        Product product = productRepository.findByIdForUpdate(original.getProduct().getId())
                .orElseThrow(() -> new ProductNotFoundException(original.getProduct().getId()));
        if (!product.isActive()) {
            throw new BusinessRuleException("Não é possível estornar movimentação de produto inativo.");
        }

        TypeOfMovement compensatingType;
        if (original.getType() == TypeOfMovement.ENTRY) {
            if (original.getQuantity() > product.getStockQuantity()) {
                throw new InsufficientStockException(product.getStockQuantity(), original.getQuantity());
            }
            product.removeStock(original.getQuantity());
            compensatingType = TypeOfMovement.EXIT;
        } else {
            product.addStock(original.getQuantity());
            compensatingType = TypeOfMovement.ENTRY;
        }

        original.markAsReversed();
        productRepository.save(product);
        stockMovementRepository.save(original);

        String auditObservation = "Estorno da movimentação #" + original.getId() + ": " + request.reason().trim();
        StockMovement compensating = new StockMovement(
                product,
                compensatingType,
                original.getQuantity(),
                auditObservation,
                original.getId()
        );
        StockMovement savedCompensating = stockMovementRepository.save(compensating);
        return stockMovementMapper.toResponse(savedCompensating);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findAll(Long productId,
                                               TypeOfMovement type,
                                               LocalDateTime startDate,
                                               LocalDateTime endDate,
                                               Pageable pageable) {
        Pageable effectivePageable = ensureDefaultSort(pageable);
        Specification<StockMovement> spec = StockMovementSpecifications.withFilters(
                productId, type, startDate, endDate);
        return stockMovementRepository.findAll(spec, effectivePageable)
                .map(stockMovementMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public StockMovementResponse findById(Long id) {
        StockMovement movement = stockMovementRepository.findById(id)
                .orElseThrow(() -> new StockMovementNotFoundException(id));
        return stockMovementMapper.toResponse(movement);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findByProductId(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }
        return stockMovementRepository.findByProductIdOrderByDateTimeDescIdDesc(productId, pageable)
                .map(stockMovementMapper::toResponse);
    }

    private Product findActiveProduct(Long productId) {
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
        if (!product.isActive()) {
            throw new BusinessRuleException("Não é possível movimentar estoque de produto inativo.");
        }
        return product;
    }

    private Pageable ensureDefaultSort(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), DEFAULT_SORT);
    }
}
