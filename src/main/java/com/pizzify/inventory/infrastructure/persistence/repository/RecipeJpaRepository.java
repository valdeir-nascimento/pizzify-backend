package com.pizzify.inventory.infrastructure.persistence.repository;

import com.pizzify.inventory.infrastructure.persistence.entity.RecipeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RecipeJpaRepository extends JpaRepository<RecipeJpaEntity, UUID> {

    Optional<RecipeJpaEntity> findByProductId(UUID productId);

    boolean existsByProductId(UUID productId);
}
