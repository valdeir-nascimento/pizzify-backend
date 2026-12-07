package com.pizzify.product.application.category.retrieve.list;

import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.gateway.CategoryQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCategoriesUseCaseImpl implements ListCategoriesUseCase {

    private final CategoryQueryGateway categoryQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<CategoryResponse>> execute(ListCategoriesQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Category> categories = categoryQuery.findAll(query.status(), page, size);
        final long total = categoryQuery.count(query.status());

        final List<CategoryResponse> content = categories.stream()
            .map(CategoryResponse::from)
            .toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
