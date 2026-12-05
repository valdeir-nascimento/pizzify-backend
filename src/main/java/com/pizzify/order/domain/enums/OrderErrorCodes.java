package com.pizzify.order.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum OrderErrorCodes implements ErrorCode {

    ORDER_NOT_FOUND("order.not_found"),
    ORDER_CUSTOMER_REQUIRED("order.customer.required"),
    ORDER_CUSTOMER_INVALID("order.customer.invalid"),
    ORDER_DELIVERY_TYPE_REQUIRED("order.delivery_type.required"),
    ORDER_ITEMS_REQUIRED("order.items.required"),
    ORDER_ITEM_QUANTITY_INVALID("order.item.quantity.invalid"),
    ORDER_ITEM_PRODUCT_INVALID("order.item.product.invalid"),
    ORDER_ADDRESS_REQUIRED("order.address.required"),
    ORDER_ADDRESS_INVALID("order.address.invalid"),
    ORDER_ADDRESS_NOT_ALLOWED("order.address.not_allowed"),
    ORDER_TRANSITION_INVALID("order.transition.invalid"),
    ORDER_CANCEL_NOT_ALLOWED("order.cancel.not_allowed"),
    VALIDATION_FAILED("order.validation_failed");

    private final String code;

    OrderErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
