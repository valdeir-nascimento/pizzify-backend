package com.pizzify.application.product.category.deactivate;

import com.pizzify.product.application.category.deactivate.DeactivateCategoryCommand;
import com.pizzify.product.application.category.deactivate.DeactivateCategoryUseCaseImpl;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.product.domain.gateway.ProductsInCategoryGateway;
import com.pizzify.product.domain.service.CategoryDeactivationService;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.pizzify.product.support.CategoryTestDataBuilder.aCategory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeactivateCategoryUseCase")
class DeactivateCategoryUseCaseTest {

    @Mock
    CategoryPersistenceGateway persistence;

    @Mock
    ProductsInCategoryGateway productsInCategory;

    DeactivateCategoryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeactivateCategoryUseCaseImpl(persistence, new CategoryDeactivationService(productsInCategory));
    }

    private Category category(CategoryStatus status) {
        return aCategory().withStatus(status).build();
    }

    @Test
    @DisplayName("Rejects deactivation with CONFLICT when the category has products")
    void givenCategoryWithProducts_whenDeactivating_thenReturnConflict() {
        // given
        Category category = category(CategoryStatus.ACTIVE);
        when(persistence.findById(any())).thenReturn(Optional.of(category));
        when(productsInCategory.existsByCategory(any())).thenReturn(true);

        // when
        Result<?> result = useCase.execute(new DeactivateCategoryCommand(category.getId().getValue()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_HAS_PRODUCTS.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects deactivation with CONFLICT when the category is already inactive")
    void givenInactiveCategory_whenDeactivating_thenReturnAlreadyInactive() {
        // given
        Category category = category(CategoryStatus.INACTIVE);
        when(persistence.findById(any())).thenReturn(Optional.of(category));
        when(productsInCategory.existsByCategory(any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(new DeactivateCategoryCommand(category.getId().getValue()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_ALREADY_INACTIVE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Deactivates and persists when the category has no products")
    void givenActiveCategoryWithoutProducts_whenDeactivating_thenPersistAndReturnSuccess() {
        // given
        Category category = category(CategoryStatus.ACTIVE);
        when(persistence.findById(any())).thenReturn(Optional.of(category));
        when(productsInCategory.existsByCategory(any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(new DeactivateCategoryCommand(category.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.INACTIVE);
        verify(persistence).save(category);
    }
}
