package com.pizzify.application.promotion.getbycode;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeUseCaseImpl;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetCouponByCodeUseCase")
class GetCouponByCodeUseCaseTest {

    @Mock
    CouponPersistenceGateway persistence;

    GetCouponByCodeUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetCouponByCodeUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Normalizes the code and returns the coupon when it exists")
    void givenExistingCode_whenGettingByCode_thenSuccessWithNormalizedLookup() {
        final Coupon coupon = aCoupon().withCode("PIZZA10").build();
        when(persistence.findByCode(any())).thenReturn(Optional.of(coupon));

        final Result<CouponResponse> result = useCase.execute(new GetCouponByCodeQuery("pizza10 "));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().code()).isEqualTo("PIZZA10");

        final ArgumentCaptor<CouponCode> captor = ArgumentCaptor.forClass(CouponCode.class);
        verify(persistence).findByCode(captor.capture());
        assertThat(captor.getValue().value()).isEqualTo("PIZZA10");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when no coupon has the code")
    void givenMissingCode_whenGettingByCode_thenNotFound() {
        when(persistence.findByCode(any())).thenReturn(Optional.empty());

        final Result<CouponResponse> result = useCase.execute(new GetCouponByCodeQuery("VERAO20"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_NOT_FOUND.code());
    }
}
