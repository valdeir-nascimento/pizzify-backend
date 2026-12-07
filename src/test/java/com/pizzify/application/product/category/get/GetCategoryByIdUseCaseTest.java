package com.pizzify.application.product.category.get;

import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdQuery;
import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdUseCaseImpl;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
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

import static com.pizzify.product.support.CategoryTestDataBuilder.aCategory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetCategoryByIdUseCase")
class GetCategoryByIdUseCaseTest {

    @Mock
    CategoryPersistenceGateway persistence;

    GetCategoryByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetCategoryByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the category when it exists")
    void givenExistingCategory_whenGetting_thenReturnSuccess() {
        // given
        Category category = aCategory().withName("Pizzas").build();
        when(persistence.findById(any())).thenReturn(Optional.of(category));

        // when
        Result<CategoryResponse> result = useCase.execute(new GetCategoryByIdQuery(category.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().name()).isEqualTo("Pizzas");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the category does not exist")
    void givenMissingCategory_whenGetting_thenReturnNotFound() {
        // given
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<CategoryResponse> result = useCase.execute(new GetCategoryByIdQuery(UUID.randomUUID()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_NOT_FOUND.code());
    }
}
