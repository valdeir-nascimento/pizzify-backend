package com.pizzify.application.promotion.create;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.create.CreateCouponCommand;
import com.pizzify.promotion.application.create.CreateCouponUseCaseImpl;
import com.pizzify.promotion.domain.enums.DiscountType;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.service.CouponUniquenessService;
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
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCouponUseCase")
class CreateCouponUseCaseTest {

    @Mock
    CouponPersistenceGateway persistence;

    @Mock
    CouponUniquenessService uniqueness;

    CreateCouponUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateCouponUseCaseImpl(persistence, uniqueness);
    }

    private CreateCouponCommand validCommand() {
        return new CreateCouponCommand("pizza10 ", "Dez por cento", DiscountType.PERCENTAGE,
            new BigDecimal("10"), Instant.now().minus(1, ChronoUnit.DAYS),
            Instant.now().plus(30, ChronoUnit.DAYS), new BigDecimal("50.00"), 100);
    }

    @Test
    @DisplayName("Creates a coupon and persists it")
    void givenValidCommand_whenCreating_thenSuccess() {
        when(persistence.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Result<CouponResponse> result = useCase.execute(validCommand());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().code()).isEqualTo("PIZZA10");
        assertThat(result.value().active()).isTrue();
        assertThat(result.value().usageCount()).isZero();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Returns CONFLICT when the code already exists")
    void givenDuplicatedCode_whenCreating_thenConflictAndDoNotSave() {
        doThrow(DomainException.with(ErrorMessage.of(
            PromotionErrorCodes.COUPON_CODE_ALREADY_EXISTS, "Já existe um cupom com esse código.", "code")))
            .when(uniqueness).requireUniqueCode(any());

        Result<CouponResponse> result = useCase.execute(validCommand());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.COUPON_CODE_ALREADY_EXISTS.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Returns VALIDATION accumulating every invalid field")
    void givenInvalidFields_whenCreating_thenValidationFailed() {
        CreateCouponCommand invalid = new CreateCouponCommand(" ", null, DiscountType.PERCENTAGE,
            new BigDecimal("150"), Instant.now().plus(30, ChronoUnit.DAYS),
            Instant.now().minus(1, ChronoUnit.DAYS), new BigDecimal("0.00"), 0);

        Result<CouponResponse> result = useCase.execute(invalid);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().code()).isEqualTo(PromotionErrorCodes.VALIDATION_FAILED.code());
        verify(persistence, never()).save(any());
    }
}
