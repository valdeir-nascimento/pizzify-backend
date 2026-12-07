package com.pizzify.order.infrastructure.persistence.repository;

import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.infrastructure.persistence.entity.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findById(UUID id);

    /**
     * Pedidos criados no intervalo [from, to] (inclusivo), ordenados por data de criação. Os itens são
     * carregados sob a transação do chamador (igual ao {@code search}); usado pelo relatório de vendas.
     */
    @Query("""
        SELECT o
        FROM OrderJpaEntity o
        WHERE o.createdAt >= :from AND o.createdAt <= :to
        ORDER BY o.createdAt ASC
        """)
    List<OrderJpaEntity> findCreatedBetween(@Param("from") Instant from, @Param("to") Instant to);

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
