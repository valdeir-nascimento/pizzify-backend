package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.infrastructure.persistence.entity.OrderConsumptionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderConsumptionJpaRepository extends JpaRepository<OrderConsumptionJpaEntity, UUID> {

    Optional<OrderConsumptionJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
