package com.pizzify.application.product.get;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.product.application.retrieve.get.GetProductByIdUseCaseImpl;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.product.support.ProductTestDataBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetProductByIdUseCase")
class GetProductByIdUseCaseTest {

    @Mock
    ProductPersistenceGateway persistence;

    GetProductByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetProductByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the product when it exists")
    void givenExistingProduct_whenGetting_thenReturnSuccess() {
        Product product = aProduct().withName("Marguerita").build();
        when(persistence.findById(any())).thenReturn(Optional.of(product));

        Result<ProductResponse> result = useCase.execute(new GetProductByIdQuery(product.getId().getValue()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().name()).isEqualTo("Marguerita");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the product does not exist")
    void givenMissingProduct_whenGetting_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<ProductResponse> result = useCase.execute(new GetProductByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NOT_FOUND.code());
    }
}
