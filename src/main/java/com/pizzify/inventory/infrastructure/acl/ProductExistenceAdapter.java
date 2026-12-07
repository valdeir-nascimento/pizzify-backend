package com.pizzify.inventory.infrastructure.acl;

import com.pizzify.inventory.domain.gateway.ProductExistenceGateway;
import com.pizzify.product.application.facade.ProductLookupFacade;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * ACL de ENTRADA do {@code inventory} para o catálogo (004): traduz a existência de um produto consultando a
 * porta pública {@link ProductLookupFacade} por id. Único ponto do contexto que conhece o {@code product};
 * não toca o agregado alheio (lê só a porta). {@code Result.success} → existe; {@code failure} → não existe.
 */
@Component("inventoryProductExistenceAdapter")
@RequiredArgsConstructor
public class ProductExistenceAdapter implements ProductExistenceGateway {

    private final ProductLookupFacade productLookupFacade;

    @Override
    public boolean exists(final UUID productId) {
        if (productId == null) {
            return false;
        }
        return productLookupFacade.getById(new GetProductByIdQuery(productId)).isSuccess();
    }
}
