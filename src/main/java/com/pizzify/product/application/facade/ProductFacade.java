package com.pizzify.product.application.facade;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.create.CreateProductCommand;
import com.pizzify.product.application.deactivate.DeactivateProductCommand;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.product.application.retrieve.list.ListProductsQuery;
import com.pizzify.product.application.reactivate.ReactivateProductCommand;
import com.pizzify.product.application.update.UpdateProductCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta única do contexto Catálogo para produtos. Estende {@link ProductLookupFacade} (consulta por id),
 * a porta estreita publicada a outros contextos (OHS), espelhando {@code OrderFacade extends
 * OrderLookupFacade}.
 */
public interface ProductFacade extends ProductLookupFacade {

    Result<ProductResponse> create(CreateProductCommand command);

    @Override
    Result<ProductResponse> getById(GetProductByIdQuery query);

    Result<PageResult<ProductResponse>> list(ListProductsQuery query);

    Result<ProductResponse> update(UpdateProductCommand command);

    Result<ProductResponse> deactivate(DeactivateProductCommand command);

    Result<ProductResponse> reactivate(ReactivateProductCommand command);
}
