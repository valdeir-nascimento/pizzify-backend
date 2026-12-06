package com.pizzify.delivery.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum DeliveryErrorCodes implements ErrorCode {

    DELIVERY_NOT_FOUND("delivery.not_found"),
    DELIVERY_ORDER_NOT_FOUND("delivery.order.not_found"),
    DELIVERY_ORDER_NOT_DELIVERY_TYPE("delivery.order.not_delivery_type"),
    DELIVERY_ORDER_NOT_READY_FOR_DELIVERY("delivery.order.not_ready_for_delivery"),
    DELIVERY_ALREADY_EXISTS("delivery.already_exists"),
    DELIVERY_ADDRESS_REQUIRED("delivery.address.required"),
    DELIVERY_CONTACT_REQUIRED("delivery.contact.required"),
    DELIVERY_TRANSITION_INVALID("delivery.transition.invalid"),
    DELIVERY_FAIL_REASON_REQUIRED("delivery.fail.reason_required"),
    DELIVERY_COURIER_NOT_FOUND("delivery.courier.not_found"),
    DELIVERY_COURIER_INACTIVE("delivery.courier.inactive"),
    DELIVERY_VALIDATION_FAILED("delivery.validation_failed"),
    COURIER_NOT_FOUND("courier.not_found"),
    COURIER_NAME_REQUIRED("courier.name.required"),
    COURIER_PHONE_INVALID("courier.phone.invalid"),
    COURIER_VALIDATION_FAILED("courier.validation_failed");

    private final String code;

    DeliveryErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
