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
import br.com.stockguard.exception.SupplierNotFoundException;
import br.com.stockguard.mapper.ProductMapper;
import br.com.stockguard.repository.CategoryRepository;
import br.com.stockguard.repository.ProductRepository;
import br.com.stockguard.repository.ProductSpecifications;
import br.com.stockguard.repository.StockMovementRepository;
import br.com.stockguard.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

// Classe responsável por organizar a operação, transformar os dados em objetos do domínio
// e aplicar as regras de negócio necessárias
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository,
                          StockMovementRepository stockMovementRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse registerProduct(ProductRequest request) {
        String normalizedCode = request.code().trim();
        if (productRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateProductCodeException(normalizedCode);
        }

        Category category = resolveCategory(request.categoryId());
        Set<Supplier> suppliers = resolveSuppliers(request.supplierIds());

        Product product = productMapper.toEntity(request, category, suppliers);
        Product saved = productRepository.save(product);
        return productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(String name,
                                         String code,
                                         Long categoryId,
                                         Long supplierId,
                                         BigDecimal minPrice,
                                         BigDecimal maxPrice,
                                         boolean includeInactive,
                                         Pageable pageable) {
        Specification<Product> spec = ProductSpecifications.withFilters(
                name, code, categoryId, supplierId, minPrice, maxPrice, includeInactive);
        return productRepository.findAll(spec, pageable)
                .map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = findEntityById(id);
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse findByCode(String code) {
        Product product = productRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ProductNotFoundException(code));
        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest request) {
        Product product = findEntityById(id);
        if (!product.isActive()) {
            throw new BusinessRuleException("Não é possível atualizar um produto inativo.");
        }

        Category category = resolveCategory(request.categoryId());
        Set<Supplier> suppliers = resolveSuppliers(request.supplierIds());

        product.updateDetails(
                request.name(),
                request.description(),
                request.price(),
                request.minimumStock(),
                category,
                suppliers
        );

        Product updated = productRepository.save(product);
        return productMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findEntityById(id);
        if (stockMovementRepository.existsByProductId(id)) {
            if (product.isActive()) {
                product.deactivate();
                productRepository.save(product);
            }
            return;
        }
        productRepository.delete(product);
    }

    private Product findEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category resolveCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }

    private Set<Supplier> resolveSuppliers(Set<Long> supplierIds) {
        if (supplierIds == null || supplierIds.isEmpty()) {
            return Set.of();
        }
        Set<Supplier> suppliers = new HashSet<>();
        for (Long supplierId : supplierIds) {
            Supplier supplier = supplierRepository.findById(supplierId)
                    .orElseThrow(() -> new SupplierNotFoundException(supplierId));
            suppliers.add(supplier);
        }
        return suppliers;
    }
}
