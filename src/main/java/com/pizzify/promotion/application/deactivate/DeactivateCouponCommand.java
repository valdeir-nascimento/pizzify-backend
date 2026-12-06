package com.pizzify.promotion.application.deactivate;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateCouponCommand(UUID id) implements Command<CouponResponse> {
}
