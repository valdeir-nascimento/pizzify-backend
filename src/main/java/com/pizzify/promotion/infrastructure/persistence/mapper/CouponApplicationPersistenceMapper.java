package com.pizzify.promotion.infrastructure.persistence.mapper;

import com.pizzify.promotion.domain.aggregate.CouponApplication;
import com.pizzify.promotion.domain.aggregate.CouponApplicationId;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponApplicationJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CouponApplicationPersistenceMapper {

    public CouponApplication toDomain(final CouponApplicationJpaEntity entity) {
        return CouponApplication.reconstitute(
            CouponApplicationId.of(entity.getId()),
            CouponId.of(entity.getCouponId()),
            entity.getOrderId(),
            Money.ofTrusted(entity.getOrderTotal()),
            Money.ofTrusted(entity.getDiscountAmount()),
            Money.ofTrusted(entity.getFinalTotal()),
            entity.getAppliedAt()
        );
    }

    public CouponApplicationJpaEntity from(final CouponApplication application) {
        final CouponApplicationJpaEntity entity = new CouponApplicationJpaEntity();
        entity.setId(application.getId().getValue());
        entity.setCouponId(application.getCouponId().getValue());
        entity.setOrderId(application.getOrderId());
        entity.setOrderTotal(application.getOrderTotal().amount());
        entity.setDiscountAmount(application.getDiscountAmount().amount());
        entity.setFinalTotal(application.getFinalTotal().amount());
        entity.setAppliedAt(application.getAppliedAt());
        return entity;
    }
}
