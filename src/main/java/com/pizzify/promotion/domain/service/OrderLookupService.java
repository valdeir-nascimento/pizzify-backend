package com.pizzify.promotion.domain.service;

import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.OrderLookupGateway;
import com.pizzify.promotion.domain.gateway.view.OrderView;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Serviço de domínio que resolve o pedido referenciado pela aplicação, exigindo que ele exista e
 * esteja no status {@code RECEIVED} (PROMO-APPLY-STATE-001), e devolve o seu total. A
 * indisponibilidade técnica da origem propaga como exceção pela porta (PROMO-ACL-FAIL-001).
 */
public class OrderLookupService {

    private static final String RECEIVED = "RECEIVED";

    private final OrderLookupGateway gateway;

    public OrderLookupService(final OrderLookupGateway gateway) {
        this.gateway = gateway;
    }

    public Money resolveReceived(final UUID orderId) {
        final OrderView order = gateway.find(orderId)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.ORDER_NOT_FOUND, "Pedido não encontrado.", null)));
        if (!RECEIVED.equals(order.status())) {
            throw DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.ORDER_NOT_RECEIVED, "O pedido não está no status 'recebido'.", null));
        }
        return order.total();
    }
}
