package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.gateway.view.CouponUsageRow;

import java.time.Instant;
import java.util.List;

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
}
