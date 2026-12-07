package com.pizzify.product.application.update;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.product.domain.service.CategoryUsabilityService;
import com.pizzify.product.domain.service.ProductUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateProductUseCaseImpl implements UpdateProductUseCase {

    private final ProductPersistenceGateway productPersistence;
    private final CategoryUsabilityService categoryUsability;
    private final ProductUniquenessService productUniqueness;

    @Override
    @Transactional
    public Result<ProductResponse> execute(UpdateProductCommand command) {
        final Optional<Product> found = productPersistence.findById(ProductId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(CatalogRefusals.productNotFound());
        }

        final Product product = found.get();
        final CategoryId categoryId = command.categoryId() == null ? null : CategoryId.of(command.categoryId());

        final Notification notification = Notification.create();
        notification.validate(() -> {
            product.update(command.name(), command.description(), categoryId, command.price());
            categoryUsability.ensureUsable(product.getCategoryId());
            productUniqueness.ensureAvailableForOther(product.getName(), product.getCategoryId(), product.getId());
            return null;
        });

        if (notification.hasErrors()) {
            return Result.failure(CatalogRefusals.from(notification));
        }

        productPersistence.save(product);
        return Result.success(ProductResponse.from(product));
    }
}
