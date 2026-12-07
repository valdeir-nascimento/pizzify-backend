package com.pizzify.payment.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum PaymentErrorCodes implements ErrorCode {

    PAYMENT_NOT_FOUND("payment.not_found"),
    PAYMENT_ORDER_NOT_FOUND("payment.order.not_found"),
    PAYMENT_ORDER_CANCELLED("payment.order.cancelled"),
    PAYMENT_ALREADY_EXISTS("payment.already_exists"),
    PAYMENT_AMOUNT_REQUIRED("payment.amount.required"),
    PAYMENT_AMOUNT_INVALID("payment.amount.invalid"),
    PAYMENT_METHOD_REQUIRED("payment.method.required"),
    PAYMENT_TRANSITION_INVALID("payment.transition.invalid"),
    PAYMENT_FAIL_REASON_REQUIRED("payment.fail.reason_required"),
    PAYMENT_REFUND_REASON_REQUIRED("payment.refund.reason_required"),
    PAYMENT_VALIDATION_FAILED("payment.validation_failed");

    private final String code;

    PaymentErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
