package com.pizzify.product.infrastructure.persistence.repository;

import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, UUID> {

    @Query("""
        SELECT COUNT(p) > 0
        FROM ProductJpaEntity p
        WHERE p.categoryId = :categoryId
          AND lower(p.name) = lower(trim(:name))
        """)
    boolean existsByNameAndCategory(@Param("name") String name, @Param("categoryId") UUID categoryId);

    @Query("""
        SELECT COUNT(p) > 0
        FROM ProductJpaEntity p
        WHERE p.categoryId = :categoryId
          AND lower(p.name) = lower(trim(:name))
          AND p.id <> :excludeId
        """)
    boolean existsOtherByNameAndCategory(@Param("name") String name, @Param("categoryId") UUID categoryId, @Param("excludeId") UUID excludeId);

    Page<ProductJpaEntity> findByCategoryId(UUID categoryId, Pageable pageable);

    Page<ProductJpaEntity> findByAvailability(ProductAvailability availability, Pageable pageable);

    Page<ProductJpaEntity> findByCategoryIdAndAvailability(UUID categoryId, ProductAvailability availability, Pageable pageable);

    long countByCategoryId(UUID categoryId);

    long countByAvailability(ProductAvailability availability);

    @Query("""
        SELECT COUNT(p)
        FROM ProductJpaEntity p
        WHERE p.categoryId = :categoryId
          AND p.availability = :availability
        """)
    long countByCategoryAndAvailability(@Param("categoryId") UUID categoryId, @Param("availability") ProductAvailability availability);
}
