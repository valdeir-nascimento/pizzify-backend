package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    @Query("""
        SELECT s
        FROM StockItemJpaEntity s
        WHERE (:status IS NULL OR s.status = :status)
          AND (:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')))
        """)
    Page<StockItemJpaEntity> search(
        @Param("status") StockItemStatus status,
        @Param("name") String name,
        Pageable pageable);

    @Query("""
        SELECT COUNT(s)
        FROM StockItemJpaEntity s
        WHERE (:status IS NULL OR s.status = :status)
          AND (:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')))
        """)
    long countSearch(@Param("status") StockItemStatus status, @Param("name") String name);

    @Query("""
        SELECT s
        FROM StockItemJpaEntity s
        WHERE s.status = com.pizzify.inventory.domain.enums.StockItemStatus.ACTIVE
          AND s.currentQuantity < s.minimumQuantity
        ORDER BY s.name
        """)
    List<StockItemJpaEntity> findBelowMinimum();
}
