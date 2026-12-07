package com.pizzify.application.payment.register;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.register.RegisterPaymentCommand;
import com.pizzify.payment.application.register.RegisterPaymentUseCaseImpl;
import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.gateway.CouponDiscountGateway;
import com.pizzify.payment.domain.gateway.OrderLookupGateway;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.payment.domain.gateway.view.OrderView;
import com.pizzify.payment.domain.service.ChargeResolutionService;
import com.pizzify.payment.domain.service.PaymentUniquenessService;
import com.pizzify.payment.domain.valueobject.Money;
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
@DisplayName("RegisterPaymentUseCase")
class RegisterPaymentUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    @Mock
    OrderLookupGateway orderLookupGateway;

    @Mock
    CouponDiscountGateway couponDiscountGateway;

    RegisterPaymentUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterPaymentUseCaseImpl(
            persistence,
            new ChargeResolutionService(orderLookupGateway, couponDiscountGateway),
            new PaymentUniquenessService(persistence));
    }

    private OrderView order(String status, String total) {
        return new OrderView(UUID.randomUUID(), Money.of(new BigDecimal(total)), status);
    }

    @Test
    @DisplayName("Registers a PENDING payment with amount = total when there is no coupon")
    void givenOrderWithoutCoupon_whenRegistering_thenPendingWithTotal() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(order("RECEIVED", "79.80")));
        when(couponDiscountGateway.discountFor(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new RegisterPaymentCommand(UUID.randomUUID(), PaymentMethod.PIX));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(PaymentStatus.PENDING.name());
        assertThat(result.value().amount()).isEqualByComparingTo(new BigDecimal("79.80"));
        assertThat(result.value().method()).isEqualTo(PaymentMethod.PIX.name());
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Registers with amount = total - discount when the order has a coupon")
    void givenOrderWithCoupon_whenRegistering_thenNetAmount() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(order("RECEIVED", "79.80")));
        when(couponDiscountGateway.discountFor(any())).thenReturn(Optional.of(Money.of(new BigDecimal("8.00"))));

        Result<PaymentResponse> result = useCase.execute(new RegisterPaymentCommand(UUID.randomUUID(), PaymentMethod.CARD));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().amount()).isEqualByComparingTo(new BigDecimal("71.80"));
    }

    @Test
    @DisplayName("Rejects with CONFLICT when a payment already exists for the order")
    void givenExistingPayment_whenRegistering_thenReturnConflict() {
        when(persistence.existsByOrderId(any())).thenReturn(true);

        Result<PaymentResponse> result = useCase.execute(new RegisterPaymentCommand(UUID.randomUUID(), PaymentMethod.PIX));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PaymentErrorCodes.PAYMENT_ALREADY_EXISTS.code());
        verify(orderLookupGateway, never()).find(any());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with order.not_found when the order does not exist")
    void givenMissingOrder_whenRegistering_thenReturnOrderNotFound() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new RegisterPaymentCommand(UUID.randomUUID(), PaymentMethod.CASH));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("orderId");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a cancelled order with order.cancelled")
    void givenCancelledOrder_whenRegistering_thenReturnOrderCancelled() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(order("CANCELLED", "79.80")));

        Result<PaymentResponse> result = useCase.execute(new RegisterPaymentCommand(UUID.randomUUID(), PaymentMethod.CASH));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("orderId");
        verify(persistence, never()).save(any());
    }
}
