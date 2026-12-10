package br.com.stockguard.repository;

import br.com.stockguard.domain.model.Product;
import br.com.stockguard.domain.model.Supplier;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> withFilters(
            String name,
            String code,
            Long categoryId,
            Long supplierId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean includeInactive
    ) {
        return Specification.where(activeFilter(includeInactive))
                .and(nameContains(name))
                .and(codeContains(code))
                .and(hasCategoryId(categoryId))
                .and(hasSupplierId(supplierId))
                .and(priceGreaterThanOrEqual(minPrice))
                .and(priceLessThanOrEqual(maxPrice));
    }

    private static Specification<Product> activeFilter(boolean includeInactive) {
        return (root, query, cb) -> includeInactive ? null : cb.isTrue(root.get("active"));
    }

    private static Specification<Product> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%");
        };
    }

    private static Specification<Product> codeContains(String code) {
        return (root, query, cb) -> {
            if (code == null || code.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("code")), "%" + code.trim().toLowerCase() + "%");
        };
    }

    private static Specification<Product> hasCategoryId(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    private static Specification<Product> hasSupplierId(Long supplierId) {
        return (root, query, cb) -> {
            if (supplierId == null) {
                return null;
            }
            query.distinct(true);
            Join<Product, Supplier> suppliers = root.join("suppliers", JoinType.INNER);
            return cb.equal(suppliers.get("id"), supplierId);
        };
    }

    private static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, cb) -> minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    private static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) -> maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }
}
