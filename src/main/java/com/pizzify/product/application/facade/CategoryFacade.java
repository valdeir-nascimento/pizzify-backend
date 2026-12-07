package com.pizzify.product.application.facade;

import com.pizzify.product.application.category.create.CreateCategoryCommand;
import com.pizzify.product.application.category.deactivate.DeactivateCategoryCommand;
import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdQuery;
import com.pizzify.product.application.category.retrieve.list.ListCategoriesQuery;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryCommand;
import com.pizzify.product.application.category.update.UpdateCategoryCommand;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface CategoryFacade {

    Result<CategoryResponse> create(CreateCategoryCommand command);

    Result<CategoryResponse> update(UpdateCategoryCommand command);

    Result<CategoryResponse> deactivate(DeactivateCategoryCommand command);

    Result<CategoryResponse> reactivate(ReactivateCategoryCommand command);

    Result<CategoryResponse> getById(GetCategoryByIdQuery query);

    Result<PageResult<CategoryResponse>> list(ListCategoriesQuery query);
}
