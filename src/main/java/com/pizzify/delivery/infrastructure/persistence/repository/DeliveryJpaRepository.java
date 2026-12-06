package com.pizzify.delivery.infrastructure.persistence.repository;

import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.infrastructure.persistence.entity.DeliveryJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DeliveryJpaRepository extends JpaRepository<DeliveryJpaEntity, UUID> {

    Optional<DeliveryJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    @Query("""
        SELECT d
        FROM DeliveryJpaEntity d
        WHERE (:status IS NULL OR d.status = :status)
          AND (:courierId IS NULL OR d.courierId = :courierId)
        """)
    Page<DeliveryJpaEntity> search(
        @Param("status") DeliveryStatus status,
        @Param("courierId") UUID courierId,
        Pageable pageable);

    @Query("""
        SELECT COUNT(d)
        FROM DeliveryJpaEntity d
        WHERE (:status IS NULL OR d.status = :status)
          AND (:courierId IS NULL OR d.courierId = :courierId)
        """)
    long countSearch(@Param("status") DeliveryStatus status, @Param("courierId") UUID courierId);
}
