package com.pizzify.product.application.category.reactivate;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReactivateCategoryUseCaseImpl implements ReactivateCategoryUseCase {

    private final CategoryPersistenceGateway categoryPersistence;

    @Override
    @Transactional
    public Result<CategoryResponse> execute(ReactivateCategoryCommand command) {
        final Optional<Category> found = categoryPersistence.findById(CategoryId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(CatalogRefusals.categoryNotFound());
        }

        final Category category = found.get();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            category.reactivate();
            return category;
        });

        if (notification.hasErrors()) {
            return Result.failure(CatalogRefusals.from(notification));
        }

        categoryPersistence.save(category);
        return Result.success(CategoryResponse.from(category));
    }
}
