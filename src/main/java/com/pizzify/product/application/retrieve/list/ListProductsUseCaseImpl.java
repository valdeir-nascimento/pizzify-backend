package com.pizzify.product.application.retrieve.list;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.gateway.ProductQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListProductsUseCaseImpl implements ListProductsUseCase {

    private final ProductQueryGateway productQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<ProductResponse>> execute(ListProductsQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);
        final CategoryId categoryId = query.categoryId() == null ? null : CategoryId.of(query.categoryId());

        final List<Product> products = productQuery.findAll(categoryId, query.availability(), page, size);
        final long total = productQuery.count(categoryId, query.availability());

        final List<ProductResponse> content = products.stream().map(ProductResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
