package com.pizzify.promotion.infrastructure.acl;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderLookupFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.promotion.domain.gateway.OrderLookupGateway;
import com.pizzify.promotion.domain.gateway.view.OrderView;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Camada anticorrupção (entrada) do {@code promotion}: lê o pedido pela porta pública do {@code order}
 * ({@link OrderLookupFacade}) e o traduz para a {@link OrderView} do domínio. É o único ponto do
 * contexto que conhece o {@code order} (PROMO-INTEG-001), e somente de leitura — o {@code promotion}
 * nunca muta o pedido (FR-016).
 *
 * <p>Um pedido inexistente vira {@link Optional#empty()}; uma falha técnica da porta propaga como
 * exceção (PROMO-ACL-FAIL-001).
 *
 * <p>Nome de bean explícito para não colidir com o {@code OrderLookupAdapter} homônimo do {@code kitchen}
 * (ambos teriam o nome padrão {@code orderLookupAdapter}); a injeção é por tipo ({@link OrderLookupGateway}).
 */
@Component("promotionOrderLookupAdapter")
@RequiredArgsConstructor
public class OrderLookupAdapter implements OrderLookupGateway {

    private final OrderLookupFacade orderLookupFacade;

    @Override
    public Optional<OrderView> find(final UUID orderId) {
        final Result<OrderResponse> result = orderLookupFacade.getById(new GetOrderByIdQuery(orderId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final OrderResponse order = result.value();
        return Optional.of(new OrderView(order.id(), Money.ofTrusted(order.total()), order.status()));
    }
}
