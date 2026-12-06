package com.pizzify.application.promotion.list;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.retrieve.list.ListCouponsQuery;
import com.pizzify.promotion.application.retrieve.list.ListCouponsUseCaseImpl;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.domain.gateway.CouponQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListCouponsUseCase")
class ListCouponsUseCaseTest {

    @Mock
    CouponQueryGateway couponQuery;

    ListCouponsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListCouponsUseCaseImpl(couponQuery);
    }

    @Test
    @DisplayName("Delegates the state/validity filters and returns a paginated page")
    void givenFilters_whenListing_thenDelegatesAndPaginates() {
        final Coupon coupon = aCoupon().withCode("PIZZA10").build();
        when(couponQuery.list(CouponState.ACTIVE, CouponValidity.CURRENT, 0, 20)).thenReturn(List.of(coupon));
        when(couponQuery.count(CouponState.ACTIVE, CouponValidity.CURRENT)).thenReturn(1L);

        final Result<PageResult<CouponResponse>> result = useCase.execute(
            new ListCouponsQuery(0, 20, CouponState.ACTIVE, CouponValidity.CURRENT));

        assertThat(result.isSuccess()).isTrue();
        final PageResult<CouponResponse> payload = result.value();
        assertThat(payload.content()).hasSize(1);
        assertThat(payload.content().getFirst().code()).isEqualTo("PIZZA10");
        assertThat(payload.totalElements()).isEqualTo(1L);
        assertThat(payload.page()).isZero();
        assertThat(payload.size()).isEqualTo(20);
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches")
    void givenNoMatch_whenListing_thenEmptyPage() {
        when(couponQuery.list(null, null, 0, 20)).thenReturn(List.of());
        when(couponQuery.count(null, null)).thenReturn(0L);

        final Result<PageResult<CouponResponse>> result = useCase.execute(new ListCouponsQuery(0, 20, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }

    @Test
    @DisplayName("Clamps the page size to the ceiling of 100")
    void givenOversizeSize_whenListing_thenClampedTo100() {
        when(couponQuery.list(null, null, 0, 100)).thenReturn(List.of());
        when(couponQuery.count(null, null)).thenReturn(0L);

        useCase.execute(new ListCouponsQuery(0, 500, null, null));

        verify(couponQuery).list(null, null, 0, 100);
    }
}
