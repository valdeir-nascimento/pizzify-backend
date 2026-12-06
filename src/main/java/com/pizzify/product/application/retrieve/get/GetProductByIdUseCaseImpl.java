package com.pizzify.product.application.retrieve.get;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetProductByIdUseCaseImpl implements GetProductByIdUseCase {

    private final ProductPersistenceGateway productPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<ProductResponse> execute(GetProductByIdQuery query) {
        return productPersistence.findById(ProductId.of(query.id()))
            .map(product -> Result.success(ProductResponse.from(product)))
            .orElseGet(() -> Result.failure(CatalogRefusals.productNotFound()));
    }
}
