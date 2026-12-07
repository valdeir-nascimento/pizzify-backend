package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.gateway.view.CouponUsageRow;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de leitura das aplicações de cupom por período, para o relatório de uso de cupons (008).
 * Devolve linhas já enriquecidas com o código do cupom ({@link CouponUsageRow}); segregada da porta de
 * persistência {@link CouponApplicationGateway} (ISP).
 */
public interface CouponApplicationQueryGateway {

    /**
     * Aplicações de cupom cujo {@code appliedAt} está no intervalo {@code [from, to]} (inclusivo),
     * ordenadas por data de aplicação.
     */
    List<CouponUsageRow> findAppliedBetween(Instant from, Instant to);

    /**
     * Aplicação de cupom de um pedido (já com o código do cupom), ou vazio quando o pedido não tem cupom.
     * Porta de leitura estreita consumida pelo {@code payment} (010) via {@code PromotionLookupFacade}.
     */
    Optional<CouponUsageRow> findByOrderId(UUID orderId);
}
