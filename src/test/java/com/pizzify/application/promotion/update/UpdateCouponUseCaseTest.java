package com.pizzify.application.promotion.update;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.update.UpdateCouponCommand;
import com.pizzify.promotion.application.update.UpdateCouponUseCaseImpl;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.DiscountType;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateCouponUseCase")
class UpdateCouponUseCaseTest {

    @Mock
    CouponPersistenceGateway persistence;

    UpdateCouponUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateCouponUseCaseImpl(persistence);
    }

    private UpdateCouponCommand command(final BigDecimal discountValue, final Instant validFrom, final Instant validUntil) {
        return new UpdateCouponCommand(UUID.randomUUID(), "Nova descrição", DiscountType.PERCENTAGE,
            discountValue, validFrom, validUntil, null, null);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the coupon does not exist")
    void givenMissingId_whenUpdating_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        final Result<CouponResponse> result = useCase.execute(command(new BigDecimal("15"),
            Instant.now().minus(1, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS)));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Updates editable fields keeping code and active state")
    void givenValidUpdate_whenUpdating_thenSuccessKeepingCodeAndActive() {
        final Coupon coupon = aCoupon().withCode("PIZZA10").active().build();
        when(persistence.findById(any())).thenReturn(Optional.of(coupon));
        when(persistence.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        final Result<CouponResponse> result = useCase.execute(command(new BigDecimal("15"),
            Instant.now().minus(1, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS)));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().code()).isEqualTo("PIZZA10");
        assertThat(result.value().active()).isTrue();
        assertThat(result.value().description()).isEqualTo("Nova descrição");
        assertThat(result.value().discountValue()).isEqualByComparingTo("15");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Returns VALIDATION and does not persist when a field is invalid, keeping code/active")
    void givenInvalidUpdate_whenUpdating_thenValidationFailed() {
        final Coupon coupon = aCoupon().withCode("PIZZA10").active().build();
        when(persistence.findById(any())).thenReturn(Optional.of(coupon));

        // Percentual fora de 1–100 e janela invertida: acumula erros.
        final Result<CouponResponse> result = useCase.execute(command(new BigDecimal("150"),
            Instant.now().plus(30, ChronoUnit.DAYS), Instant.now().minus(1, ChronoUnit.DAYS)));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.VALIDATION_FAILED.code());
        assertThat(coupon.getCode().value()).isEqualTo("PIZZA10");
        assertThat(coupon.isActive()).isTrue();
        verify(persistence, never()).save(any());
    }
}
