package com.pizzify.product.application.facade;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.create.CreateProductCommand;
import com.pizzify.product.application.create.CreateProductUseCase;
import com.pizzify.product.application.deactivate.DeactivateProductCommand;
import com.pizzify.product.application.deactivate.DeactivateProductUseCase;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.product.application.retrieve.get.GetProductByIdUseCase;
import com.pizzify.product.application.retrieve.list.ListProductsQuery;
import com.pizzify.product.application.retrieve.list.ListProductsUseCase;
import com.pizzify.product.application.reactivate.ReactivateProductCommand;
import com.pizzify.product.application.reactivate.ReactivateProductUseCase;
import com.pizzify.product.application.update.UpdateProductCommand;
import com.pizzify.product.application.update.UpdateProductUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductFacadeApplicationService implements ProductFacade {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeactivateProductUseCase deactivateProductUseCase;
    private final ReactivateProductUseCase reactivateProductUseCase;

    @Override
    public Result<ProductResponse> create(CreateProductCommand command) {
        return createProductUseCase.execute(command);
    }

    @Override
    public Result<ProductResponse> getById(GetProductByIdQuery query) {
        return getProductByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<ProductResponse>> list(ListProductsQuery query) {
        return listProductsUseCase.execute(query);
    }

    @Override
    public Result<ProductResponse> update(UpdateProductCommand command) {
        return updateProductUseCase.execute(command);
    }

    @Override
    public Result<ProductResponse> deactivate(DeactivateProductCommand command) {
        return deactivateProductUseCase.execute(command);
    }

    @Override
    public Result<ProductResponse> reactivate(ReactivateProductCommand command) {
        return reactivateProductUseCase.execute(command);
    }
}
