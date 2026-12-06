package com.pizzify.application.product.list;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.retrieve.list.ListProductsQuery;
import com.pizzify.product.application.retrieve.list.ListProductsUseCaseImpl;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.domain.gateway.ProductQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static com.pizzify.product.support.ProductTestDataBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListProductsUseCase")
class ListProductsUseCaseTest {

    @Mock
    ProductQueryGateway queryGateway;

    ListProductsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListProductsUseCaseImpl(queryGateway);
    }

    @Test
    @DisplayName("Returns a page with no filters")
    void givenNoFilters_whenListing_thenReturnPage() {
        when(queryGateway.findAll(isNull(), isNull(), eq(0), eq(20)))
            .thenReturn(List.of(aProduct().withName("Marguerita").build()));
        when(queryGateway.count(isNull(), isNull())).thenReturn(1L);

        Result<PageResult<ProductResponse>> result = useCase.execute(new ListProductsQuery(0, 20, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Passes the category and availability filters through to the gateway")
    void givenFilters_whenListing_thenForwardFilters() {
        UUID categoryId = UUID.randomUUID();
        when(queryGateway.findAll(any(CategoryId.class), eq(ProductAvailability.AVAILABLE), eq(0), eq(20)))
            .thenReturn(List.of());
        when(queryGateway.count(any(CategoryId.class), eq(ProductAvailability.AVAILABLE))).thenReturn(0L);

        Result<PageResult<ProductResponse>> result =
            useCase.execute(new ListProductsQuery(0, 20, categoryId, ProductAvailability.AVAILABLE));

        assertThat(result.isSuccess()).isTrue();
        verify(queryGateway).findAll(any(CategoryId.class), eq(ProductAvailability.AVAILABLE), eq(0), eq(20));
    }

    @Test
    @DisplayName("Caps the page size at 100")
    void givenOversizedPage_whenListing_thenCapSize() {
        when(queryGateway.findAll(isNull(), isNull(), eq(0), eq(100))).thenReturn(List.of());
        when(queryGateway.count(isNull(), isNull())).thenReturn(0L);

        Result<PageResult<ProductResponse>> result = useCase.execute(new ListProductsQuery(0, 500, null, null));

        assertThat(result.value().size()).isEqualTo(100);
    }
}
