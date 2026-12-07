package com.pizzify.order.domain.service;

import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.gateway.ProductLookupGateway;
import com.pizzify.order.domain.gateway.view.ProductView;
import com.pizzify.order.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, no registro do pedido, um produto do item (deve existir e estar disponível), sobre a porta
 * ACL — sem o domínio conhecer o contexto de Catálogo (INTEG-001).
 */
public class ProductLookupService {

    private final ProductLookupGateway productLookup;

    public ProductLookupService(final ProductLookupGateway productLookup) {
        this.productLookup = productLookup;
    }

    /**
     * Resolve um produto existente e disponível, com nome e preço unitário em snapshot.
     *
     * @throws DomainException quando o produto falta, não existe ou está indisponível
     *     ({@code order.item.product.invalid}).
     */
    public ResolvedProduct resolveAvailable(final UUID productId) {
        if (productId == null) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_ITEM_PRODUCT_INVALID, "Produto do item é inválido.", "items"));
        }
        final ProductView view = productLookup.find(productId)
            .filter(ProductView::available)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_ITEM_PRODUCT_INVALID, "Produto indisponível ou inexistente.", "items")));
        return new ResolvedProduct(view.name(), Money.ofTrusted(view.unitPrice()));
    }
}
