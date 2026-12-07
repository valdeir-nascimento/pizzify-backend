package com.pizzify.application.product.category.create;

import com.pizzify.product.application.category.create.CreateCategoryCommand;
import com.pizzify.product.application.category.create.CreateCategoryUseCaseImpl;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCategoryUseCase")
class CreateCategoryUseCaseTest {

    @Mock
    CategoryPersistenceGateway persistence;

    @Mock
    CategoryUniquenessGateway uniqueness;

    CreateCategoryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateCategoryUseCaseImpl(persistence, new CategoryUniquenessService(uniqueness));
    }

    @Test
    @DisplayName("Persists and returns the category when the name is valid and free")
    void givenValidCommand_whenCreating_thenPersistAndReturnSuccess() {
        // given
        when(uniqueness.existsByName(any())).thenReturn(false);

        // when
        Result<?> result = useCase.execute(new CreateCategoryCommand("Pizzas"));

        // then
        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects a duplicated name with CONFLICT and does not save")
    void givenDuplicatedName_whenCreating_thenReturnConflictAndDoNotSave() {
        // given
        when(uniqueness.existsByName(any())).thenReturn(true);

        // when
        Result<?> result = useCase.execute(new CreateCategoryCommand("Pizzas"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.CATEGORY_NAME_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an invalid name with VALIDATION without querying uniqueness or saving")
    void givenInvalidName_whenCreating_thenReturnValidationAndDoNotSave() {
        // when
        Result<?> result = useCase.execute(new CreateCategoryCommand(""));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.VALIDATION_FAILED.code());
        verify(uniqueness, never()).existsByName(any());
        verify(persistence, never()).save(any());
    }
}
