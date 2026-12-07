package com.pizzify.application.promotion.apply;

import com.pizzify.promotion.application.apply.ApplyCouponCommand;
import com.pizzify.promotion.application.apply.ApplyCouponUseCaseImpl;
import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.CouponApplicationGateway;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.service.CouponUniquenessService;
import com.pizzify.promotion.domain.service.OrderLookupService;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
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

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApplyCouponUseCase")
class ApplyCouponUseCaseTest {

    @Mock
    CouponPersistenceGateway couponPersistence;

    @Mock
    CouponApplicationGateway couponApplications;

    @Mock
    OrderLookupService orderLookupService;

    @Mock
    CouponUniquenessService couponUniqueness;

    ApplyCouponUseCaseImpl useCase;

    private final UUID orderId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new ApplyCouponUseCaseImpl(couponPersistence, couponApplications, orderLookupService, couponUniqueness);
    }

    private ApplyCouponCommand command() {
        return new ApplyCouponCommand("PIZZA10", orderId);
    }

    @Test
    @DisplayName("Applies the coupon, records it and increments usage")
    void givenEligible_whenApplying_thenSuccess() {
        Coupon coupon = aCoupon().withCode("PIZZA10").withPercentage("10").build();
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(coupon));
        when(orderLookupService.resolveReceived(orderId)).thenReturn(Money.of(new BigDecimal("80.00")));
        when(couponApplications.save(any())).thenAnswer(i -> i.getArgument(0));
        when(couponPersistence.save(any())).thenAnswer(i -> i.getArgument(0));

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().discountAmount()).isEqualByComparingTo("8.00");
        assertThat(result.value().finalTotal()).isEqualByComparingTo("72.00");
        assertThat(coupon.getUsageCount()).isEqualTo(1);
        verify(couponApplications).save(any());
        verify(couponPersistence).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the coupon code does not exist")
    void givenMissingCoupon_whenApplying_thenNotFound() {
        when(couponPersistence.findByCode(any())).thenReturn(Optional.empty());

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_NOT_FOUND.code());
        verify(couponApplications, never()).save(any());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order does not exist")
    void givenMissingOrder_whenApplying_thenNotFound() {
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(aCoupon().build()));
        when(orderLookupService.resolveReceived(orderId)).thenThrow(DomainException.with(
            ErrorMessage.of(PromotionErrorCodes.ORDER_NOT_FOUND, "Pedido não encontrado.", null)));

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.ORDER_NOT_FOUND.code());
        verify(couponApplications, never()).save(any());
    }

    @Test
    @DisplayName("Returns CONFLICT when the order is not RECEIVED")
    void givenNotReceived_whenApplying_thenConflict() {
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(aCoupon().build()));
        when(orderLookupService.resolveReceived(orderId)).thenThrow(DomainException.with(
            ErrorMessage.of(PromotionErrorCodes.ORDER_NOT_RECEIVED, "O pedido não está no status 'recebido'.", null)));

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.ORDER_NOT_RECEIVED.code());
        verify(couponApplications, never()).save(any());
    }

    @Test
    @DisplayName("Returns CONFLICT when the order already has a coupon applied")
    void givenDuplicateApplication_whenApplying_thenConflict() {
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(aCoupon().build()));
        when(orderLookupService.resolveReceived(orderId)).thenReturn(Money.of(new BigDecimal("80.00")));
        doThrow(DomainException.with(ErrorMessage.of(
            PromotionErrorCodes.COUPON_APPLICATION_DUPLICATE, "Este pedido já tem um cupom aplicado.", null)))
            .when(couponUniqueness).requireNoApplicationFor(orderId);

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_APPLICATION_DUPLICATE.code());
        verify(couponApplications, never()).save(any());
    }

    @Test
    @DisplayName("Returns VALIDATION and does not increment usage when the coupon is ineligible")
    void givenIneligibleCoupon_whenApplying_thenValidation() {
        Coupon inactive = aCoupon().inactive().build();
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(inactive));
        when(orderLookupService.resolveReceived(orderId)).thenReturn(Money.of(new BigDecimal("80.00")));

        Result<ApplyCouponResponse> result = useCase.execute(command());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.VALIDATION_FAILED.code());
        assertThat(inactive.getUsageCount()).isZero();
        verify(couponApplications, never()).save(any());
        verify(couponPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Propagates a technical ACL failure and persists nothing")
    void givenAclTechnicalFailure_whenApplying_thenPropagateAndDoNotSave() {
        when(couponPersistence.findByCode(any())).thenReturn(Optional.of(aCoupon().build()));
        when(orderLookupService.resolveReceived(orderId)).thenThrow(new IllegalStateException("order service down"));

        assertThatThrownBy(() -> useCase.execute(command())).isInstanceOf(IllegalStateException.class);

        verify(couponApplications, never()).save(any());
        verify(couponPersistence, never()).save(any());
    }
}
