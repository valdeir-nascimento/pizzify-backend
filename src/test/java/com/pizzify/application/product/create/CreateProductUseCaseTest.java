package com.pizzify.application.product.create;

import com.pizzify.product.application.create.CreateProductCommand;
import com.pizzify.product.application.create.CreateProductUseCaseImpl;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryStateGateway;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.product.domain.gateway.ProductUniquenessGateway;
import com.pizzify.product.domain.service.CategoryUsabilityService;
import com.pizzify.product.domain.service.ProductUniquenessService;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateProductUseCase")
class CreateProductUseCaseTest {

    @Mock
    ProductPersistenceGateway persistence;

    @Mock
    CategoryStateGateway categoryState;

    @Mock
    ProductUniquenessGateway productUniqueness;

    CreateProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateProductUseCaseImpl(
            persistence,
            new CategoryUsabilityService(categoryState),
            new ProductUniquenessService(productUniqueness));
    }

    private CreateProductCommand validCommand() {
        return new CreateProductCommand("Marguerita", "Clássica", UUID.randomUUID(), new BigDecimal("39.90"));
    }

    @Test
    @DisplayName("Persists and returns the product when data is valid and category is active and free")
    void givenValidCommand_whenCreating_thenPersistAndReturnSuccess() {
        when(categoryState.findStatusById(any())).thenReturn(Optional.of(CategoryStatus.ACTIVE));
        when(productUniqueness.existsByNameAndCategory(any(), any())).thenReturn(false);

        Result<?> result = useCase.execute(validCommand());

        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects an inexistent or inactive category with VALIDATION on categoryId")
    void givenUnusableCategory_whenCreating_thenReturnValidationAndDoNotSave() {
        when(categoryState.findStatusById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(validCommand());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("categoryId");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a duplicated name within the category with CONFLICT")
    void givenDuplicatedName_whenCreating_thenReturnConflictAndDoNotSave() {
        when(categoryState.findStatusById(any())).thenReturn(Optional.of(CategoryStatus.ACTIVE));
        when(productUniqueness.existsByNameAndCategory(any(), any())).thenReturn(true);

        Result<?> result = useCase.execute(validCommand());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an invalid price with VALIDATION without querying the category or saving")
    void givenInvalidPrice_whenCreating_thenReturnValidationAndDoNotSave() {
        CreateProductCommand command =
            new CreateProductCommand("Marguerita", "Clássica", UUID.randomUUID(), null);

        Result<?> result = useCase.execute(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("price");
        verify(categoryState, never()).findStatusById(any());
        verify(persistence, never()).save(any());
    }
}
