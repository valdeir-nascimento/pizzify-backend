package com.pizzify.product.application.facade;

import com.pizzify.product.application.category.create.CreateCategoryCommand;
import com.pizzify.product.application.category.create.CreateCategoryUseCase;
import com.pizzify.product.application.category.deactivate.DeactivateCategoryCommand;
import com.pizzify.product.application.category.deactivate.DeactivateCategoryUseCase;
import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdQuery;
import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdUseCase;
import com.pizzify.product.application.category.retrieve.list.ListCategoriesQuery;
import com.pizzify.product.application.category.retrieve.list.ListCategoriesUseCase;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryCommand;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryUseCase;
import com.pizzify.product.application.category.update.UpdateCategoryCommand;
import com.pizzify.product.application.category.update.UpdateCategoryUseCase;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryFacadeApplicationService implements CategoryFacade {

    private final CreateCategoryUseCase createCategoryUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;
    private final DeactivateCategoryUseCase deactivateCategoryUseCase;
    private final ReactivateCategoryUseCase reactivateCategoryUseCase;
    private final GetCategoryByIdUseCase getCategoryByIdUseCase;
    private final ListCategoriesUseCase listCategoriesUseCase;

    @Override
    public Result<CategoryResponse> create(CreateCategoryCommand command) {
        return createCategoryUseCase.execute(command);
    }

    @Override
    public Result<CategoryResponse> update(UpdateCategoryCommand command) {
        return updateCategoryUseCase.execute(command);
    }

    @Override
    public Result<CategoryResponse> deactivate(DeactivateCategoryCommand command) {
        return deactivateCategoryUseCase.execute(command);
    }

    @Override
    public Result<CategoryResponse> reactivate(ReactivateCategoryCommand command) {
        return reactivateCategoryUseCase.execute(command);
    }

    @Override
    public Result<CategoryResponse> getById(GetCategoryByIdQuery query) {
        return getCategoryByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<CategoryResponse>> list(ListCategoriesQuery query) {
        return listCategoriesUseCase.execute(query);
    }
}
