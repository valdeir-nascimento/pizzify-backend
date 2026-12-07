package com.pizzify.promotion.application.retrieve.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetCouponByIdUseCase extends QueryUseCase<GetCouponByIdQuery, CouponResponse> {
}
