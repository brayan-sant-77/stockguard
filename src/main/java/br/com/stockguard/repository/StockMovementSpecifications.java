package br.com.stockguard.repository;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.StockMovement;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class StockMovementSpecifications {

    private StockMovementSpecifications() {
    }

    public static Specification<StockMovement> withFilters(
            Long productId,
            TypeOfMovement type,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        return Specification.where(hasProductId(productId))
                .and(hasType(type))
                .and(dateAfterOrEqual(startDate))
                .and(dateBeforeOrEqual(endDate));
    }

    private static Specification<StockMovement> hasProductId(Long productId) {
        return (root, query, cb) -> productId == null ? null : cb.equal(root.get("product").get("id"), productId);
    }

    private static Specification<StockMovement> hasType(TypeOfMovement type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    private static Specification<StockMovement> dateAfterOrEqual(LocalDateTime startDate) {
        return (root, query, cb) -> startDate == null ? null : cb.greaterThanOrEqualTo(root.get("dateTime"), startDate);
    }

    private static Specification<StockMovement> dateBeforeOrEqual(LocalDateTime endDate) {
        return (root, query, cb) -> endDate == null ? null : cb.lessThanOrEqualTo(root.get("dateTime"), endDate);
    }
}
