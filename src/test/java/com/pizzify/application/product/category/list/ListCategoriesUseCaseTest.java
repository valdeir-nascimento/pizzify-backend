package com.pizzify.application.product.category.list;

import com.pizzify.product.application.category.retrieve.list.ListCategoriesQuery;
import com.pizzify.product.application.category.retrieve.list.ListCategoriesUseCaseImpl;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.product.support.CategoryTestDataBuilder.aCategory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListCategoriesUseCase")
class ListCategoriesUseCaseTest {

    @Mock
    CategoryQueryGateway queryGateway;

    ListCategoriesUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListCategoriesUseCaseImpl(queryGateway);
    }

    private Category category(String name) {
        return aCategory().withName(name).build();
    }

    @Test
    @DisplayName("Returns a paginated page of categories with no status filter")
    void givenNoFilter_whenListing_thenReturnPage() {
        // given
        when(queryGateway.findAll(isNull(), eq(0), eq(20))).thenReturn(List.of(category("Pizzas"), category("Bebidas")));
        when(queryGateway.count(isNull())).thenReturn(2L);

        // when
        Result<PageResult<CategoryResponse>> result = useCase.execute(new ListCategoriesQuery(0, 20, null));

        // then
        assertThat(result.isSuccess()).isTrue();
        PageResult<CategoryResponse> page = result.value();
        assertThat(page.content()).hasSize(2);
        assertThat(page.totalElements()).isEqualTo(2L);
        assertThat(page.page()).isZero();
    }

    @Test
    @DisplayName("Caps the page size at 100 and applies the status filter")
    void givenOversizedPageAndStatus_whenListing_thenCapAndFilter() {
        // given
        when(queryGateway.findAll(eq(CategoryStatus.ACTIVE), eq(0), eq(100))).thenReturn(List.of(category("Pizzas")));
        when(queryGateway.count(eq(CategoryStatus.ACTIVE))).thenReturn(1L);

        // when
        Result<PageResult<CategoryResponse>> result =
            useCase.execute(new ListCategoriesQuery(0, 500, CategoryStatus.ACTIVE));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().size()).isEqualTo(100);
        verify(queryGateway).findAll(eq(CategoryStatus.ACTIVE), eq(0), eq(100));
    }

    @Test
    @DisplayName("Defaults the page size to 20 when a non-positive size is given")
    void givenNonPositiveSize_whenListing_thenDefaultTo20() {
        // given
        when(queryGateway.findAll(isNull(), eq(0), eq(20))).thenReturn(List.of());
        when(queryGateway.count(isNull())).thenReturn(0L);

        // when
        Result<PageResult<CategoryResponse>> result = useCase.execute(new ListCategoriesQuery(0, 0, null));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().size()).isEqualTo(20);
    }
}
