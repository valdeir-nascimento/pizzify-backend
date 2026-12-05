package com.pizzify.application.order.place;

import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.order.application.place.PlaceOrderItemCommand;
import com.pizzify.order.application.place.PlaceOrderUseCaseImpl;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.gateway.CustomerLookupGateway;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
import com.pizzify.order.domain.gateway.ProductLookupGateway;
import com.pizzify.order.domain.gateway.view.AddressView;
import com.pizzify.order.domain.gateway.view.CustomerView;
import com.pizzify.order.domain.gateway.view.ProductView;
import com.pizzify.order.domain.service.CustomerLookupService;
import com.pizzify.order.domain.service.ProductLookupService;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PlaceOrderUseCase")
class PlaceOrderUseCaseTest {

    @Mock
    OrderPersistenceGateway orderPersistence;

    @Mock
    CustomerLookupGateway customerLookupGateway;

    @Mock
    ProductLookupGateway productLookupGateway;

    PlaceOrderUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new PlaceOrderUseCaseImpl(
            orderPersistence,
            new CustomerLookupService(customerLookupGateway),
            new ProductLookupService(productLookupGateway));
    }

    private CustomerView activeCustomer(final UUID addressId) {
        return new CustomerView(true, "Maria Souza", "+55 11 99999-0000",
            List.of(new AddressView(addressId, "Rua das Pizzas", "100", null, "Centro", "Sao Paulo", "SP", "01001-000")));
    }

    private ProductView availableProduct() {
        return new ProductView(true, "Margherita", new BigDecimal("39.90"));
    }

    private PlaceOrderCommand deliveryCommand(final UUID addressId, final UUID productId, final int quantity) {
        return new PlaceOrderCommand(UUID.randomUUID(), "DELIVERY", addressId,
            List.of(new PlaceOrderItemCommand(productId, quantity)));
    }

    @Test
    @DisplayName("Persists and returns the order for a valid delivery request")
    void givenValidDelivery_whenPlacing_thenPersistAndReturnSuccess() {
        UUID addressId = UUID.randomUUID();
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(addressId)));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(availableProduct()));

        Result<?> result = useCase.execute(deliveryCommand(addressId, UUID.randomUUID(), 2));

        assertThat(result.isSuccess()).isTrue();
        verify(orderPersistence).save(any());
    }

    @Test
    @DisplayName("Rejects an inexistent or inactive customer with VALIDATION on customerId")
    void givenInactiveCustomer_whenPlacing_thenReturnValidationAndDoNotSave() {
        UUID addressId = UUID.randomUUID();
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(
            new CustomerView(false, "Maria", "+55 11 99999-0000", List.of())));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(availableProduct()));

        Result<?> result = useCase.execute(deliveryCommand(addressId, UUID.randomUUID(), 1));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("customerId");
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an unavailable product with VALIDATION on items")
    void givenUnavailableProduct_whenPlacing_thenReturnValidationAndDoNotSave() {
        UUID addressId = UUID.randomUUID();
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(addressId)));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(
            new ProductView(false, "Margherita", new BigDecimal("39.90"))));

        Result<?> result = useCase.execute(deliveryCommand(addressId, UUID.randomUUID(), 1));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(OrderErrorCodes.VALIDATION_FAILED.code());
        assertThat(result.error().details()).containsKey("items");
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Accumulates multiple invalid items in a single response")
    void givenMultipleInvalidItems_whenPlacing_thenAccumulateAndDoNotSave() {
        UUID addressId = UUID.randomUUID();
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(addressId)));
        when(productLookupGateway.find(any())).thenReturn(Optional.empty());

        PlaceOrderCommand command = new PlaceOrderCommand(UUID.randomUUID(), "DELIVERY", addressId, List.of(
            new PlaceOrderItemCommand(UUID.randomUUID(), 1),
            new PlaceOrderItemCommand(UUID.randomUUID(), 1)));

        Result<?> result = useCase.execute(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("items");
        verify(productLookupGateway, times(2)).find(any());
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an address that does not belong to the customer with VALIDATION on addressId")
    void givenThirdPartyAddress_whenPlacing_thenReturnValidationAddressInvalid() {
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(UUID.randomUUID())));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(availableProduct()));

        Result<?> result = useCase.execute(deliveryCommand(UUID.randomUUID(), UUID.randomUUID(), 1));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("addressId");
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a delivery order without an address with VALIDATION on addressId")
    void givenDeliveryWithoutAddress_whenPlacing_thenReturnValidationAddressRequired() {
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(UUID.randomUUID())));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(availableProduct()));

        Result<?> result = useCase.execute(deliveryCommand(null, UUID.randomUUID(), 1));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("addressId");
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a pickup order carrying an address with VALIDATION on addressId")
    void givenPickupWithAddress_whenPlacing_thenReturnValidationAddressNotAllowed() {
        when(customerLookupGateway.find(any())).thenReturn(Optional.of(activeCustomer(UUID.randomUUID())));
        when(productLookupGateway.find(any())).thenReturn(Optional.of(availableProduct()));

        PlaceOrderCommand command = new PlaceOrderCommand(UUID.randomUUID(), "PICKUP", UUID.randomUUID(),
            List.of(new PlaceOrderItemCommand(UUID.randomUUID(), 1)));

        Result<?> result = useCase.execute(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("addressId");
        verify(orderPersistence, never()).save(any());
    }
}
