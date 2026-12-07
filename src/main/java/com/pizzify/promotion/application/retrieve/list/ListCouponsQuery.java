package com.pizzify.promotion.application.retrieve.list;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

/**
 * Listagem paginada de cupons. {@code state}/{@code validity} são opcionais ({@code null} = todos).
 */
public record ListCouponsQuery(int page, int size, CouponState state, CouponValidity validity)
    implements Query<PageResult<CouponResponse>> {
}
