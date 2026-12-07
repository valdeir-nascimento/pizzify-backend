package com.pizzify.promotion.application.retrieve.list;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListCouponsUseCase extends QueryUseCase<ListCouponsQuery, PageResult<CouponResponse>> {
}
