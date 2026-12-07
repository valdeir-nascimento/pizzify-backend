package com.pizzify.application.product.update;

import com.pizzify.product.application.update.UpdateProductCommand;
import com.pizzify.product.application.update.UpdateProductUseCaseImpl;
import com.pizzify.product.domain.aggregate.Product;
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

import static com.pizzify.product.support.ProductTestDataBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateProductUseCase")
class UpdateProductUseCaseTest {

    @Mock
    ProductPersistenceGateway persistence;

    @Mock
    CategoryStateGateway categoryState;

    @Mock
    ProductUniquenessGateway productUniqueness;

    UpdateProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateProductUseCaseImpl(
            persistence,
            new CategoryUsabilityService(categoryState),
            new ProductUniquenessService(productUniqueness));
    }

    private UpdateProductCommand command(BigDecimal price) {
        return new UpdateProductCommand(UUID.randomUUID(), "Marguerita Especial", "Nova receita", UUID.randomUUID(), price);
    }

    private Product existingProduct() {
        return aProduct().withName("Marguerita").build();
    }

    @Test
    @DisplayName("Persists and returns the product when data is valid, category active and name free")
    void givenValidCommand_whenUpdating_thenPersistAndReturnSuccess() {
        when(persistence.findById(any())).thenReturn(Optional.of(existingProduct()));
        when(categoryState.findStatusById(any())).thenReturn(Optional.of(CategoryStatus.ACTIVE));
        when(productUniqueness.existsOtherByNameAndCategory(any(), any(), any())).thenReturn(false);

        Result<?> result = useCase.execute(command(new BigDecimal("45.00")));

        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the product does not exist")
    void givenMissingProduct_whenUpdating_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(command(new BigDecimal("45.00")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a name colliding with another product in the category with CONFLICT")
    void givenDuplicatedNameForOther_whenUpdating_thenReturnConflictAndDoNotSave() {
        when(persistence.findById(any())).thenReturn(Optional.of(existingProduct()));
        when(categoryState.findStatusById(any())).thenReturn(Optional.of(CategoryStatus.ACTIVE));
        when(productUniqueness.existsOtherByNameAndCategory(any(), any(), any())).thenReturn(true);

        Result<?> result = useCase.execute(command(new BigDecimal("45.00")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an inexistent or inactive target category with VALIDATION on categoryId")
    void givenUnusableCategory_whenUpdating_thenReturnValidationAndDoNotSave() {
        when(persistence.findById(any())).thenReturn(Optional.of(existingProduct()));
        when(categoryState.findStatusById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(command(new BigDecimal("45.00")));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("categoryId");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a non-positive price with VALIDATION without touching category or saving")
    void givenInvalidPrice_whenUpdating_thenReturnValidationAndDoNotSave() {
        when(persistence.findById(any())).thenReturn(Optional.of(existingProduct()));

        Result<?> result = useCase.execute(command(BigDecimal.ZERO));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("price");
        verify(categoryState, never()).findStatusById(any());
        verify(persistence, never()).save(any());
    }
}
