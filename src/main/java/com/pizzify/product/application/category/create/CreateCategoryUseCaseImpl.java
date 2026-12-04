package com.pizzify.product.application.category.create;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.product.domain.service.CategoryUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCategoryUseCaseImpl implements CreateCategoryUseCase {

    private final CategoryPersistenceGateway categoryPersistence;
    private final CategoryUniquenessService categoryUniqueness;

    @Override
    @Transactional
    public Result<CategoryResponse> execute(CreateCategoryCommand command) {
        final Notification notification = Notification.create();

        final Category category = notification.validate(() -> {
            final Category created = Category.create(command.name());
            categoryUniqueness.ensureAvailable(created.getName());
            return created;
        });

        if (notification.hasErrors()) {
            return Result.failure(CatalogRefusals.from(notification));
        }

        categoryPersistence.save(category);
        return Result.success(CategoryResponse.from(category));
    }
}
