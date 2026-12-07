package com.pizzify.application.product.category.reactivate;

import com.pizzify.product.application.category.reactivate.ReactivateCategoryCommand;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryUseCaseImpl;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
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

import static com.pizzify.product.support.CategoryTestDataBuilder.aCategory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReactivateCategoryUseCase")
class ReactivateCategoryUseCaseTest {

    @Mock
    CategoryPersistenceGateway persistence;

    ReactivateCategoryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReactivateCategoryUseCaseImpl(persistence);
    }

    private Category category(CategoryStatus status) {
        return aCategory().withStatus(status).build();
    }

    @Test
    @DisplayName("Rejects reactivation with CONFLICT when the category is already active")
    void givenActiveCategory_whenReactivating_thenReturnAlreadyActive() {
        // given
        Category category = category(CategoryStatus.ACTIVE);
        when(persistence.findById(any())).thenReturn(Optional.of(category));

        // when
        Result<?> result = useCase.execute(new ReactivateCategoryCommand(category.getId().getValue()));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_ALREADY_ACTIVE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Reactivates and persists when the category is inactive")
    void givenInactiveCategory_whenReactivating_thenPersistAndReturnSuccess() {
        // given
        Category category = category(CategoryStatus.INACTIVE);
        when(persistence.findById(any())).thenReturn(Optional.of(category));

        // when
        Result<?> result = useCase.execute(new ReactivateCategoryCommand(category.getId().getValue()));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
        verify(persistence).save(category);
    }
}
