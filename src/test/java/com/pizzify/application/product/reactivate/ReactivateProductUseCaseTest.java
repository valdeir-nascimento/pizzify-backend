package com.pizzify.application.product.reactivate;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.reactivate.ReactivateProductCommand;
import com.pizzify.product.application.reactivate.ReactivateProductUseCaseImpl;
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
@DisplayName("ReactivateProductUseCase")
class ReactivateProductUseCaseTest {

    @Mock
    ProductPersistenceGateway persistence;

    ReactivateProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReactivateProductUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Makes an unavailable product available and persists it")
    void givenUnavailableProduct_whenReactivating_thenReturnAvailable() {
        when(persistence.findById(any())).thenReturn(Optional.of(aProduct().unavailable().build()));

        Result<ProductResponse> result = useCase.execute(new ReactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().availability()).isEqualTo(ProductAvailability.AVAILABLE.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects reactivating an already available product with CONFLICT")
    void givenAvailableProduct_whenReactivating_thenReturnConflictAndDoNotSave() {
        when(persistence.findById(any())).thenReturn(Optional.of(aProduct().available().build()));

        Result<ProductResponse> result = useCase.execute(new ReactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the product does not exist")
    void givenMissingProduct_whenReactivating_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<ProductResponse> result = useCase.execute(new ReactivateProductCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CatalogErrorCodes.PRODUCT_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }
}
