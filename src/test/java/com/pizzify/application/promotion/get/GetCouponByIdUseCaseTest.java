package com.pizzify.application.promotion.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdUseCaseImpl;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetCouponByIdUseCase")
class GetCouponByIdUseCaseTest {

    @Mock
    CouponPersistenceGateway persistence;

    GetCouponByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetCouponByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the coupon when it exists")
    void givenExistingCoupon_whenGettingById_thenSuccess() {
        final Coupon coupon = aCoupon().withCode("PIZZA10").build();
        when(persistence.findById(any())).thenReturn(Optional.of(coupon));

        final Result<CouponResponse> result = useCase.execute(new GetCouponByIdQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().code()).isEqualTo("PIZZA10");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the coupon does not exist")
    void givenMissingCoupon_whenGettingById_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        final Result<CouponResponse> result = useCase.execute(new GetCouponByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_NOT_FOUND.code());
    }
}
