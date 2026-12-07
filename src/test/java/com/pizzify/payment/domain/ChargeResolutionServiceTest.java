package com.pizzify.payment.domain;

import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.gateway.CouponDiscountGateway;
import com.pizzify.payment.domain.gateway.OrderLookupGateway;
import com.pizzify.payment.domain.gateway.view.OrderView;
import com.pizzify.payment.domain.service.ChargeResolutionService;
import com.pizzify.payment.domain.service.ResolvedCharge;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChargeResolutionService")
class ChargeResolutionServiceTest {

    @Mock
    OrderLookupGateway orderLookup;

    @Mock
    CouponDiscountGateway couponDiscount;

    ChargeResolutionService service;

    @BeforeEach
    void setUp() {
        service = new ChargeResolutionService(orderLookup, couponDiscount);
    }

    private OrderView order(String status, String total) {
        return new OrderView(UUID.randomUUID(), Money.of(new BigDecimal(total)), status);
    }

    @Test
    @DisplayName("Resolves amount = total when the order has no coupon")
    void givenOrderWithoutCoupon_whenResolving_thenAmountIsTotal() {
        when(orderLookup.find(any())).thenReturn(Optional.of(order("OUT_FOR_DELIVERY", "79.80")));
        when(couponDiscount.discountFor(any())).thenReturn(Optional.empty());

        ResolvedCharge charge = service.resolve(UUID.randomUUID());

        assertThat(charge.amount()).isEqualTo(Money.of(new BigDecimal("79.80")));
    }

    @Test
    @DisplayName("Resolves amount = total - discount when the order has a coupon")
    void givenOrderWithCoupon_whenResolving_thenAmountIsNet() {
        when(orderLookup.find(any())).thenReturn(Optional.of(order("RECEIVED", "79.80")));
        when(couponDiscount.discountFor(any())).thenReturn(Optional.of(Money.of(new BigDecimal("8.00"))));

        ResolvedCharge charge = service.resolve(UUID.randomUUID());

        assertThat(charge.amount()).isEqualTo(Money.of(new BigDecimal("71.80")));
    }

    @Test
    @DisplayName("Rejects a missing order with order.not_found")
    void givenMissingOrder_whenResolving_thenThrowOrderNotFound() {
        when(orderLookup.find(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_ORDER_NOT_FOUND));
    }

    @Test
    @DisplayName("Rejects a cancelled order with order.cancelled")
    void givenCancelledOrder_whenResolving_thenThrowOrderCancelled() {
        when(orderLookup.find(any())).thenReturn(Optional.of(order("CANCELLED", "79.80")));

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_ORDER_CANCELLED));
    }

    @Test
    @DisplayName("Rejects a negative net amount (defensive) with amount.invalid")
    void givenDiscountGreaterThanTotal_whenResolving_thenThrowAmountInvalid() {
        when(orderLookup.find(any())).thenReturn(Optional.of(order("RECEIVED", "10.00")));
        when(couponDiscount.discountFor(any())).thenReturn(Optional.of(Money.of(new BigDecimal("15.00"))));

        assertThatThrownBy(() -> service.resolve(UUID.randomUUID()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(PaymentErrorCodes.PAYMENT_AMOUNT_INVALID));
    }
}
