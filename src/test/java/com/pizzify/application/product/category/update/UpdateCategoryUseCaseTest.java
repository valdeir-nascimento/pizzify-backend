package com.pizzify.application.product.category.update;

import com.pizzify.product.application.category.update.UpdateCategoryCommand;
import com.pizzify.product.application.category.update.UpdateCategoryUseCaseImpl;
import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.product.domain.gateway.CategoryUniquenessGateway;
import com.pizzify.product.domain.service.CategoryUniquenessService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateCategoryUseCase")
class UpdateCategoryUseCaseTest {

    @Mock
    CategoryPersistenceGateway persistence;

    @Mock
    CategoryUniquenessGateway uniqueness;

    UpdateCategoryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateCategoryUseCaseImpl(persistence, new CategoryUniquenessService(uniqueness));
    }

    private Category existingCategory() {
        return aCategory().withName("Pizzas").build();
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the category does not exist")
    void givenMissingCategory_whenUpdating_thenReturnNotFound() {
        // given
        when(persistence.findById(any())).thenReturn(Optional.empty());

        // when
        Result<?> result = useCase.execute(new UpdateCategoryCommand(UUID.randomUUID(), "Bebidas"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a name already used by another category with CONFLICT")
    void givenNameUsedByOther_whenUpdating_thenReturnConflict() {
        // given
        Category category = existingCategory();
        when(persistence.findById(any())).thenReturn(Optional.of(category));
        when(uniqueness.existsOtherByName(eq("Bebidas"), any())).thenReturn(true);

        // when
        Result<?> result = useCase.execute(new UpdateCategoryCommand(category.getId().getValue(), "Bebidas"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_NAME_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Updates and persists when the new name is valid and free")
    void givenValidName_whenUpdating_thenPersistAndReturnSuccess() {
        // given
        Category category = existingCategory();
        when(persistence.findById(any())).thenReturn(Optional.of(category));
        when(uniqueness.existsOtherByName(any(), any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(new UpdateCategoryCommand(category.getId().getValue(), "Bebidas"));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(category.getName()).isEqualTo("Bebidas");
        verify(persistence).save(category);
    }
}
