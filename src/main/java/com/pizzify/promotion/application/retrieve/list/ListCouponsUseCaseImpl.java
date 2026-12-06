package com.pizzify.promotion.application.retrieve.list;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.gateway.CouponQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCouponsUseCaseImpl implements ListCouponsUseCase {

    private final CouponQueryGateway couponQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<CouponResponse>> execute(final ListCouponsQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Coupon> coupons = couponQuery.list(query.state(), query.validity(), page, size);
        final long total = couponQuery.count(query.state(), query.validity());

        final List<CouponResponse> content = coupons.stream().map(CouponResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
