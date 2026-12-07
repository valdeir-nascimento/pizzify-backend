package com.pizzify.product.infrastructure.persistence.repository;

import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, UUID> {

    @Query("""
        SELECT COUNT(c) > 0
        FROM CategoryJpaEntity c
        WHERE lower(c.name) = lower(trim(:name))
        """)
    boolean existsByNameIgnoreCase(@Param("name") String name);

    @Query("""
        SELECT COUNT(c) > 0
        FROM CategoryJpaEntity c
        WHERE lower(c.name) = lower(trim(:name))
          AND c.id <> :excludeId
        """)
    boolean existsOtherByNameIgnoreCase(@Param("name") String name, @Param("excludeId") UUID excludeId);

    Page<CategoryJpaEntity> findByStatus(CategoryStatus status, Pageable pageable);

    long countByStatus(CategoryStatus status);

    @Query("SELECT c.status FROM CategoryJpaEntity c WHERE c.id = :id")
    Optional<CategoryStatus> findStatusById(@Param("id") UUID id);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM product WHERE category_id = :categoryId)", nativeQuery = true)
    boolean existsProductInCategory(@Param("categoryId") UUID categoryId);
}
