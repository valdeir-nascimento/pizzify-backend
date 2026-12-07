package com.pizzify.product.application.category.retrieve.get;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCategoryByIdUseCaseImpl implements GetCategoryByIdUseCase {

    private final CategoryPersistenceGateway categoryPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<CategoryResponse> execute(GetCategoryByIdQuery query) {
        return categoryPersistence.findById(CategoryId.of(query.id()))
            .map(category -> Result.success(CategoryResponse.from(category)))
            .orElseGet(() -> Result.failure(CatalogRefusals.categoryNotFound()));
    }
}
