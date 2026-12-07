package com.pizzify.promotion.application.apply;

import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ApplyCouponCommand(String code, UUID orderId) implements Command<ApplyCouponResponse> {
}
