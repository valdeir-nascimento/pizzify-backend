package com.pizzify.order.infrastructure.persistence.repository;

import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.infrastructure.persistence.entity.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findById(UUID id);

    @Query("""
        SELECT o
        FROM OrderJpaEntity o
        WHERE (:customerId IS NULL OR o.customerId = :customerId)
          AND (:status IS NULL OR o.status = :status)
        """)
    Page<OrderJpaEntity> search(
        @Param("customerId") UUID customerId,
        @Param("status") OrderStatus status,
        Pageable pageable);

    @Query("""
        SELECT COUNT(o)
        FROM OrderJpaEntity o
        WHERE (:customerId IS NULL OR o.customerId = :customerId)
          AND (:status IS NULL OR o.status = :status)
        """)
    long countSearch(@Param("customerId") UUID customerId, @Param("status") OrderStatus status);
}
