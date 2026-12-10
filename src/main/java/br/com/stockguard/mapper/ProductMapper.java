package br.com.stockguard.mapper;

import br.com.stockguard.domain.model.Category;
import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.Supplier;
import br.com.stockguard.dto.request.ProductRequest;
import br.com.stockguard.dto.response.ProductResponse;
import br.com.stockguard.dto.response.SupplierResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Component
public class ProductMapper {

    private final CategoryMapper categoryMapper;
    private final SupplierMapper supplierMapper;

    public ProductMapper(CategoryMapper categoryMapper, SupplierMapper supplierMapper) {
        this.categoryMapper = categoryMapper;
        this.supplierMapper = supplierMapper;
    }

    public Product toEntity(ProductRequest request, Category category, Set<Supplier> suppliers) {
        return new Product(
                request.name(),
                request.description(),
                request.code(),
                request.price(),
                request.stockQuantity(),
                request.minimumStock(),
                category,
                suppliers
        );
    }

    public ProductResponse toResponse(Product product) {
        List<SupplierResponse> supplierResponses = product.getSuppliers().stream()
                .sorted(Comparator.comparing(Supplier::getCompanyName, String.CASE_INSENSITIVE_ORDER))
                .map(supplierMapper::toResponse)
                .toList();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getCode(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getMinimumStock(),
                product.getStockStatus(),
                product.isActive(),
                product.getDeletedAt(),
                categoryMapper.toResponse(product.getCategory()),
                supplierResponses
        );
    }
}
