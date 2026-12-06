package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.OrderLookupGateway;
import com.pizzify.promotion.domain.gateway.view.OrderView;
import com.pizzify.promotion.domain.service.OrderLookupService;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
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
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderLookupService")
class OrderLookupServiceTest {

    @Mock
    OrderLookupGateway gateway;

    OrderLookupService service;

    private final UUID orderId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new OrderLookupService(gateway);
    }

    @Test
    @DisplayName("Returns the total when the order exists and is RECEIVED")
    void givenReceivedOrder_whenResolving_thenReturnTotal() {
        when(gateway.find(orderId)).thenReturn(Optional.of(
            new OrderView(orderId, Money.of(new BigDecimal("80.00")), "RECEIVED")));

        Money total = service.resolveReceived(orderId);

        assertThat(total.amount()).isEqualByComparingTo("80.00");
    }

    @Test
    @DisplayName("Refuses order.not_found when the order is absent")
    void givenMissingOrder_whenResolving_thenNotFound() {
        when(gateway.find(orderId)).thenReturn(Optional.empty());

        DomainException ex = catchThrowableOfType(() -> service.resolveReceived(orderId), DomainException.class);

        assertThat(ex.getErrors().getFirst().code()).isEqualTo(PromotionErrorCodes.ORDER_NOT_FOUND);
    }

    @Test
    @DisplayName("Refuses order.not_received when the status is not RECEIVED")
    void givenNonReceivedOrder_whenResolving_thenNotReceived() {
        when(gateway.find(orderId)).thenReturn(Optional.of(
            new OrderView(orderId, Money.of(new BigDecimal("80.00")), "PREPARING")));

        DomainException ex = catchThrowableOfType(() -> service.resolveReceived(orderId), DomainException.class);

        assertThat(ex.getErrors().getFirst().code()).isEqualTo(PromotionErrorCodes.ORDER_NOT_RECEIVED);
    }
}
