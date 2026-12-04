package com.pizzify.product.application.create;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.product.domain.service.CategoryUsabilityService;
import com.pizzify.product.domain.service.ProductUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final ProductPersistenceGateway productPersistence;
    private final CategoryUsabilityService categoryUsability;
    private final ProductUniquenessService productUniqueness;

    @Override
    @Transactional
    public Result<ProductResponse> execute(CreateProductCommand command) {
        final Notification notification = Notification.create();
        final CategoryId categoryId = command.categoryId() == null ? null : CategoryId.of(command.categoryId());

        final Product product = notification.validate(() -> {
            final Product created = Product.create(
                command.name(), command.description(), categoryId, command.price());
            categoryUsability.ensureUsable(created.getCategoryId());
            productUniqueness.ensureAvailable(created.getName(), created.getCategoryId());
            return created;
        });

        if (notification.hasErrors()) {
            return Result.failure(CatalogRefusals.from(notification));
        }

        productPersistence.save(product);
        return Result.success(ProductResponse.from(product));
    }
}
