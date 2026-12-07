package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.aggregate.CouponApplication;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.valueobject.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CouponApplication aggregate")
class CouponApplicationTest {

    @Test
    @DisplayName("record: creates an immutable snapshot")
    void givenConsistentValues_whenRecording_thenSnapshot() {
        UUID orderId = UUID.randomUUID();
        CouponId couponId = CouponId.newId();
        Instant now = Instant.now();

        CouponApplication application = CouponApplication.record(
            couponId, orderId,
            Money.of(new BigDecimal("80.00")), Money.of(new BigDecimal("8.00")),
            Money.of(new BigDecimal("72.00")), now);

        assertThat(application.getId()).isNotNull();
        assertThat(application.getCouponId()).isEqualTo(couponId);
        assertThat(application.getOrderId()).isEqualTo(orderId);
        assertThat(application.getOrderTotal().amount()).isEqualByComparingTo("80.00");
        assertThat(application.getDiscountAmount().amount()).isEqualByComparingTo("8.00");
        assertThat(application.getFinalTotal().amount()).isEqualByComparingTo("72.00");
        assertThat(application.getAppliedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("record: rejects values where finalTotal != orderTotal - discountAmount")
    void givenInconsistentValues_whenRecording_thenThrow() {
        assertThatThrownBy(() -> CouponApplication.record(
            CouponId.newId(), UUID.randomUUID(),
            Money.of(new BigDecimal("80.00")), Money.of(new BigDecimal("8.00")),
            Money.of(new BigDecimal("70.00")), Instant.now()))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
