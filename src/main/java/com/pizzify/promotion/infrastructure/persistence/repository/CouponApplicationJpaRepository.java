package com.pizzify.promotion.infrastructure.persistence.repository;

import com.pizzify.promotion.infrastructure.persistence.entity.CouponApplicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CouponApplicationJpaRepository extends JpaRepository<CouponApplicationJpaEntity, UUID> {
    boolean existsByOrderId(UUID orderId);
}
