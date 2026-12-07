package com.pizzify.promotion.infrastructure.persistence.repository;

import com.pizzify.promotion.infrastructure.persistence.entity.CouponJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CouponJpaRepository extends JpaRepository<CouponJpaEntity, UUID> {

    Optional<CouponJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    @Query("""
        SELECT c
        FROM CouponJpaEntity c
        WHERE (:active IS NULL OR c.active = :active)
          AND (:validity IS NULL
               OR (:validity = 'FUTURE'  AND c.validFrom > :now)
               OR (:validity = 'CURRENT' AND c.validFrom <= :now AND c.validUntil >= :now)
               OR (:validity = 'EXPIRED' AND c.validUntil < :now))
        """)
    Page<CouponJpaEntity> search(
        @Param("active") Boolean active,
        @Param("validity") String validity,
        @Param("now") Instant now,
        Pageable pageable);

    @Query("""
        SELECT COUNT(c)
        FROM CouponJpaEntity c
        WHERE (:active IS NULL OR c.active = :active)
          AND (:validity IS NULL
               OR (:validity = 'FUTURE'  AND c.validFrom > :now)
               OR (:validity = 'CURRENT' AND c.validFrom <= :now AND c.validUntil >= :now)
               OR (:validity = 'EXPIRED' AND c.validUntil < :now))
        """)
    long countSearch(
        @Param("active") Boolean active,
        @Param("validity") String validity,
        @Param("now") Instant now);
}
