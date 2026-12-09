package com.pizzify.promotion.infrastructure.persistence.mapper;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.promotion.domain.valueobject.Discount;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.promotion.domain.valueobject.ValidityWindow;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CouponPersistenceMapper {

    public Coupon toDomain(final CouponJpaEntity entity) {
        return Coupon.builder()
            .id(CouponId.of(entity.getId()))
            .code(CouponCode.of(entity.getCode()))
            .description(entity.getDescription())
            .discount(Discount.reconstitute(entity.getDiscountType(), entity.getDiscountValue()))
            .validityWindow(ValidityWindow.reconstitute(entity.getValidFrom(), entity.getValidUntil()))
            .minimumOrderTotal(entity.getMinimumOrderTotal() == null ? null : Money.ofTrusted(entity.getMinimumOrderTotal()))
            .usageLimit(entity.getUsageLimit())
            .usageCount(entity.getUsageCount())
            .active(entity.isActive())
            .version(entity.getVersion() == null ? 0L : entity.getVersion())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public CouponJpaEntity from(final Coupon coupon) {
        final CouponJpaEntity entity = new CouponJpaEntity();
        apply(coupon, entity);
        return entity;
    }

    public void apply(final Coupon coupon, final CouponJpaEntity entity) {
        entity.setId(coupon.getId().getValue());
        entity.setCode(coupon.getCode().value());
        entity.setDescription(coupon.getDescription());
        entity.setDiscountType(coupon.getDiscount().type());
        entity.setDiscountValue(coupon.getDiscount().value());
        entity.setValidFrom(coupon.getValidityWindow().startsAt());
        entity.setValidUntil(coupon.getValidityWindow().endsAt());
        entity.setMinimumOrderTotal(coupon.getMinimumOrderTotal() == null ? null : coupon.getMinimumOrderTotal().amount());
        entity.setUsageLimit(coupon.getUsageLimit());
        entity.setUsageCount(coupon.getUsageCount());
        entity.setActive(coupon.isActive());
        entity.setCreatedAt(coupon.getCreatedAt());
        entity.setUpdatedAt(coupon.getUpdatedAt());
    }
}
