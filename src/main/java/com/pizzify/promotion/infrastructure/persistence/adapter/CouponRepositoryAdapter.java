package com.pizzify.promotion.infrastructure.persistence.adapter;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.gateway.CouponQueryGateway;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponJpaEntity;
import com.pizzify.promotion.infrastructure.persistence.mapper.CouponPersistenceMapper;
import com.pizzify.promotion.infrastructure.persistence.repository.CouponJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CouponRepositoryAdapter implements CouponPersistenceGateway, CouponQueryGateway {

    private final CouponJpaRepository couponJpaRepository;
    private final CouponPersistenceMapper mapper;

    @Override
    public Coupon save(final Coupon coupon) {
        final CouponJpaEntity entity = couponJpaRepository.findById(coupon.getId().getValue())
            .map(managed -> {
                mapper.apply(coupon, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(coupon));
        couponJpaRepository.save(entity);
        return coupon;
    }

    @Override
    public Optional<Coupon> findById(final CouponId id) {
        return couponJpaRepository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public Optional<Coupon> findByCode(final CouponCode code) {
        return couponJpaRepository.findByCode(code.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(final CouponCode code) {
        return couponJpaRepository.existsByCode(code.value());
    }

    @Override
    public List<Coupon> list(final CouponState state, final CouponValidity validity, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by("code"));
        return couponJpaRepository.search(activeFrom(state), nameOf(validity), Instant.now(), pageable)
            .map(mapper::toDomain)
            .getContent();
    }

    @Override
    public long count(final CouponState state, final CouponValidity validity) {
        return couponJpaRepository.countSearch(activeFrom(state), nameOf(validity), Instant.now());
    }

    private static Boolean activeFrom(final CouponState state) {
        return state == null ? null : state == CouponState.ACTIVE;
    }

    private static String nameOf(final CouponValidity validity) {
        return validity == null ? null : validity.name();
    }
}
