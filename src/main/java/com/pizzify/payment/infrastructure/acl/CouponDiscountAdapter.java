package com.pizzify.payment.infrastructure.acl;

import com.pizzify.payment.domain.gateway.CouponDiscountGateway;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.promotion.application.facade.PromotionLookupFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * ACL de entrada do {@code payment}: lê o desconto do cupom aplicado a um pedido pela porta pública estreita
 * do {@code promotion} ({@link PromotionLookupFacade}) e traduz o {@code discountAmount} para o
 * {@link Money} próprio. Vazio quando o pedido não tem cupom (PAY-INTEG-001/PAY-INTEG-002).
 */
@Component("paymentCouponDiscountAdapter")
@RequiredArgsConstructor
public class CouponDiscountAdapter implements CouponDiscountGateway {

    private final PromotionLookupFacade promotionLookup;

    @Override
    public Optional<Money> discountFor(final UUID orderId) {
        return promotionLookup.findApplicationByOrder(orderId)
            .map(application -> Money.ofTrusted(application.discountAmount()));
    }
}
