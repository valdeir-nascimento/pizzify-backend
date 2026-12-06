package com.pizzify.promotion.application.retrieve.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetCouponByIdQuery(UUID id) implements Query<CouponResponse> {
}
