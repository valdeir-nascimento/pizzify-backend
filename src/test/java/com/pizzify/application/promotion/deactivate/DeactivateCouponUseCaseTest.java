package com.pizzify.application.promotion.deactivate;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.deactivate.DeactivateCouponCommand;
import com.pizzify.promotion.application.deactivate.DeactivateCouponUseCaseImpl;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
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

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeactivateCouponUseCase")
class DeactivateCouponUseCaseTest {

    @Mock
    CouponPersistenceGateway persistence;

    DeactivateCouponUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeactivateCouponUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the coupon does not exist")
    void givenMissingId_whenDeactivating_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        final Result<CouponResponse> result = useCase.execute(new DeactivateCouponCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Deactivates an active coupon")
    void givenActiveCoupon_whenDeactivating_thenInactive() {
        final Coupon coupon = aCoupon().active().build();
        when(persistence.findById(any())).thenReturn(Optional.of(coupon));
        when(persistence.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        final Result<CouponResponse> result = useCase.execute(new DeactivateCouponCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().active()).isFalse();
        assertThat(coupon.isActive()).isFalse();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Returns CONFLICT when the coupon is already inactive")
    void givenInactiveCoupon_whenDeactivating_thenAlreadyInactive() {
        final Coupon coupon = aCoupon().inactive().build();
        when(persistence.findById(any())).thenReturn(Optional.of(coupon));

        final Result<CouponResponse> result = useCase.execute(new DeactivateCouponCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_ALREADY_INACTIVE.code());
        verify(persistence, never()).save(any());
    }
}
