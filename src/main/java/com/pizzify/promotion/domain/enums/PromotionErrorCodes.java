package com.pizzify.promotion.domain.enums;

import com.pizzify.shared.domain.ErrorCode;


public enum PromotionErrorCodes implements ErrorCode {

    // Cupom — não encontrado / conflitos de estado
    COUPON_NOT_FOUND("promotion.coupon.not_found"),
    COUPON_CODE_ALREADY_EXISTS("promotion.coupon.code_already_exists"),
    COUPON_ALREADY_INACTIVE("promotion.coupon.already_inactive"),

    // Cupom — recusas de elegibilidade na aplicação
    COUPON_INACTIVE("promotion.coupon.inactive"),
    COUPON_NOT_IN_VALIDITY_WINDOW("promotion.coupon.not_in_validity_window"),
    COUPON_USAGE_LIMIT_REACHED("promotion.coupon.usage_limit_reached"),
    COUPON_BELOW_MINIMUM_ORDER("promotion.coupon.below_minimum_order"),

    // Aplicação — unicidade por pedido
    COUPON_APPLICATION_DUPLICATE("promotion.coupon.application.duplicate"),

    // Pedido (referência externa via ACL)
    ORDER_NOT_FOUND("promotion.order.not_found"),
    ORDER_NOT_RECEIVED("promotion.order.not_received"),

    // Validação de campos do cupom
    CODE_REQUIRED("promotion.code.required"),
    DISCOUNT_INVALID("promotion.discount.invalid"),
    VALIDITY_WINDOW_INVALID("promotion.validity_window.invalid"),
    MINIMUM_ORDER_INVALID("promotion.minimum_order.invalid"),
    USAGE_LIMIT_INVALID("promotion.usage_limit.invalid"),

    // Validação de topo (múltiplos erros acumulados)
    VALIDATION_FAILED("promotion.validation_failed");

    private final String code;

    PromotionErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
