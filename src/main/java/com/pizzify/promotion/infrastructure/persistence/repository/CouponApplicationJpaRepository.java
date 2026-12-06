package com.pizzify.promotion.infrastructure.persistence.repository;

import com.pizzify.promotion.domain.gateway.view.CouponUsageRow;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponApplicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CouponApplicationJpaRepository extends JpaRepository<CouponApplicationJpaEntity, UUID> {
    boolean existsByOrderId(UUID orderId);

    /**
     * Aplicações de cupom aplicadas no intervalo [from, to] (inclusivo), já com o código do cupom
     * (join explícito por {@code coupon_id}), ordenadas por {@code appliedAt}. Projeta direto na view
     * de leitura {@link CouponUsageRow} usada pelo relatório de cupons (008).
     */
    @Query("""
        SELECT new com.pizzify.promotion.domain.gateway.view.CouponUsageRow(
            ca.orderId, c.code, ca.discountAmount, ca.appliedAt)
        FROM CouponApplicationJpaEntity ca, CouponJpaEntity c
        WHERE ca.couponId = c.id
          AND ca.appliedAt >= :from AND ca.appliedAt <= :to
        ORDER BY ca.appliedAt ASC
        """)
    List<CouponUsageRow> findAppliedBetween(@Param("from") Instant from, @Param("to") Instant to);
}
