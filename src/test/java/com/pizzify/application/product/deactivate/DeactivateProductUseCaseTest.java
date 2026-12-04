package com.pizzify.application.product.deactivate;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.deactivate.DeactivateProductCommand;
import com.pizzify.product.application.deactivate.DeactivateProductUseCaseImpl;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.ProductAvailability;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeactivateProductUseCase")
class DeactivateProductUseCaseTest {

    @Mock
    ProductPersistenceGateway persistence;

    DeactivateProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeactivateProductUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Makes an available product unavailable and persists it")
    void givenAvailableProduct_whenDeactivating_thenReturnUnavailable() {
        when(persistence.findById(any())).thenReturn(Optional.of(aProduct().available().build()));

        Result<ProductResponse> result = useCase.execute(new DeactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().availability()).isEqualTo(ProductAvailability.UNAVAILABLE.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects deactivating an already unavailable product with CONFLICT")
    void givenUnavailableProduct_whenDeactivating_thenReturnConflictAndDoNotSave() {
        when(persistence.findById(any())).thenReturn(Optional.of(aProduct().unavailable().build()));

        Result<ProductResponse> result = useCase.execute(new DeactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the product does not exist")
    void givenMissingProduct_whenDeactivating_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<ProductResponse> result = useCase.execute(new DeactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }
}
