package com.pizzify.promotion.application.retrieve.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.shared.application.Query;

public record GetCouponByCodeQuery(String code) implements Query<CouponResponse> {
}
