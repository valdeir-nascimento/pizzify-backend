package com.pizzify.promotion.application.facade;

import com.pizzify.promotion.application.common.CouponApplicationView;

import java.time.Instant;
import java.util.List;

/**
 * Porta pública publicada do {@code promotion} para leitura das aplicações de cupom por período
 * (Open Host Service), oferecida ao contexto {@code reporting} (008). Contrato estreito e agnóstico de
 * quem consome: devolve as aplicações de cupom cujo {@code appliedAt} está no intervalo {@code [from, to]},
 * nunca as operações de cadastro/aplicação/consulta de cupom (ver {@link PromotionFacade}).
 */
public interface PromotionReportingFacade {

    List<CouponApplicationView> findApplications(Instant from, Instant to);
}
