package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.apply.ApplyCouponCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ApplyCouponRequest(
    @NotBlank(message = "O código do cupom é obrigatório.")
    String code,

    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId) {
    public ApplyCouponCommand from() {
        return new ApplyCouponCommand(code, orderId);
    }
}
