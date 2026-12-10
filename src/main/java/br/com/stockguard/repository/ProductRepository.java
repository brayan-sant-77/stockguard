package br.com.stockguard.repository;

import br.com.stockguard.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(Long id);

    Optional<Product> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCategoryId(Long categoryId);

    boolean existsBySuppliersId(Long supplierId);

    long countByActiveTrue();

    long countByActiveTrueAndStockQuantity(int stockQuantity);

    @Query("""
            SELECT COUNT(p)
            FROM Product p
            WHERE p.active = true
              AND p.stockQuantity > 0
              AND p.stockQuantity < p.minimumStock
            """)
    long countLowStockActiveProducts();

    @Query("""
            SELECT p
            FROM Product p
            JOIN FETCH p.category
            WHERE p.active = true
              AND (p.stockQuantity = 0 OR p.stockQuantity < p.minimumStock)
            ORDER BY p.stockQuantity ASC, p.name ASC
            """)
    List<Product> findAlertProducts();

    @Query("""
            SELECT c.id, c.name, COUNT(p)
            FROM Category c
            LEFT JOIN Product p ON p.category = c AND p.active = true
            GROUP BY c.id, c.name
            ORDER BY c.name ASC
            """)
    List<Object[]> countActiveProductsByCategory();
}
