package com.pizzify.order.infrastructure.acl;

import com.pizzify.order.domain.gateway.ProductLookupGateway;
import com.pizzify.order.domain.gateway.view.ProductView;
import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.facade.ProductFacade;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Camada anticorrupção (INTEG-001): único ponto do contexto Pedidos que conhece o contexto de
 * Catálogo. Traduz {@code ProductResponse} (porta pública do Catálogo) na {@code view} do domínio de
 * pedidos, isolando-o de alterações no outro contexto.
 */
@Component
@RequiredArgsConstructor
public class ProductLookupAdapter implements ProductLookupGateway {

    private static final String AVAILABLE = "AVAILABLE";

    private final ProductFacade productFacade;

    @Override
    public Optional<ProductView> find(final UUID productId) {
        final Result<ProductResponse> result = productFacade.getById(new GetProductByIdQuery(productId));
        if (result.isFailure()) {
            return Optional.empty();
        }
        final ProductResponse product = result.value();
        return Optional.of(new ProductView(AVAILABLE.equals(product.availability()), product.name(), product.price()));
    }
}
