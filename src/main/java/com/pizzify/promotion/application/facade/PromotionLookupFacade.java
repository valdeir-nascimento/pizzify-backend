package com.pizzify.promotion.application.facade;

import com.pizzify.promotion.application.common.CouponApplicationView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta pública estreita publicada do {@code promotion} (Open Host Service, PAY-INTEG-002), oferecida ao
 * contexto {@code payment} (010) para compor o valor líquido de um pedido. Contrato agnóstico de
 * consumidor: devolve a aplicação de cupom de um pedido (ou vazio quando não há), nunca o agregado nem as
 * operações de cadastro/aplicação de cupom (ver {@link PromotionFacade}).
 */
public interface PromotionLookupFacade {

    Optional<CouponApplicationView> findApplicationByOrder(UUID orderId);
}
