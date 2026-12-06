package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.apply.ApplyCouponCommand;

import java.util.UUID;

public record ApplyCouponRequest(String code, UUID orderId) {

    public ApplyCouponCommand from() {
        return new ApplyCouponCommand(code, orderId);
    }
}
