package com.pizzify.payment.infrastructure.persistence.repository;

import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, UUID> {

    Optional<PaymentJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);

    @Query("""
        SELECT p
        FROM PaymentJpaEntity p
        WHERE (:status IS NULL OR p.status = :status)
          AND (:method IS NULL OR p.method = :method)
        """)
    Page<PaymentJpaEntity> search(
        @Param("status") PaymentStatus status,
        @Param("method") PaymentMethod method,
        Pageable pageable);

    @Query("""
        SELECT COUNT(p)
        FROM PaymentJpaEntity p
        WHERE (:status IS NULL OR p.status = :status)
          AND (:method IS NULL OR p.method = :method)
        """)
    long countSearch(@Param("status") PaymentStatus status, @Param("method") PaymentMethod method);
}
