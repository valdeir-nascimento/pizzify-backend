package com.pizzify.delivery.infrastructure.persistence.repository;

import com.pizzify.delivery.infrastructure.persistence.entity.CourierJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourierJpaRepository extends JpaRepository<CourierJpaEntity, UUID> {
}
