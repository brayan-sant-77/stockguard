package br.com.stockguard.repository;

import br.com.stockguard.domain.enums.TypeOfMovement;
import br.com.stockguard.domain.model.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long>, JpaSpecificationExecutor<StockMovement> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM StockMovement m WHERE m.id = :id")
    Optional<StockMovement> findByIdForUpdate(@Param("id") Long id);

    boolean existsByProductId(Long productId);

    Page<StockMovement> findByProductIdOrderByDateTimeDescIdDesc(Long productId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(m.quantity), 0)
            FROM StockMovement m
            WHERE m.type = :type
              AND m.dateTime BETWEEN :start AND :end
            """)
    long sumQuantityByTypeAndPeriod(@Param("type") TypeOfMovement type,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);

    @Query("""
            SELECT COUNT(m)
            FROM StockMovement m
            WHERE m.type = :type
              AND m.dateTime BETWEEN :start AND :end
            """)
    long countByTypeAndPeriod(@Param("type") TypeOfMovement type,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end);

    @Query("""
            SELECT p.id, p.name, p.code, COUNT(m), SUM(m.quantity)
            FROM StockMovement m
            JOIN m.product p
            WHERE m.dateTime BETWEEN :start AND :end
            GROUP BY p.id, p.name, p.code
            ORDER BY SUM(m.quantity) DESC, COUNT(m) DESC
            """)
    List<Object[]> findTopMovedProductsInPeriod(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end,
                                                Pageable pageable);
}
