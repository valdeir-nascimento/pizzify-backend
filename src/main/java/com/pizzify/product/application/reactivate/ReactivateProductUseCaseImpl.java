package com.pizzify.product.application.reactivate;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReactivateProductUseCaseImpl implements ReactivateProductUseCase {

    private final ProductPersistenceGateway productPersistence;

    @Override
    @Transactional
    public Result<ProductResponse> execute(ReactivateProductCommand command) {
        final Optional<Product> found = productPersistence.findById(ProductId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(CatalogRefusals.productNotFound());
        }

        final Product product = found.get();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            product.reactivate();
            return product;
        });

        if (notification.hasErrors()) {
            return Result.failure(CatalogRefusals.from(notification));
        }

        productPersistence.save(product);
        return Result.success(ProductResponse.from(product));
    }
}
