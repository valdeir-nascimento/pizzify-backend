package com.pizzify.kitchen.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum KitchenErrorCodes implements ErrorCode {

    KITCHEN_TICKET_NOT_FOUND("kitchen.ticket.not_found"),
    KITCHEN_ORDER_NOT_FOUND("kitchen.order.not_found"),
    KITCHEN_ORDER_NOT_PREPARING("kitchen.order.not_preparing"),
    KITCHEN_TICKET_ALREADY_EXISTS("kitchen.ticket.already_exists"),
    KITCHEN_ITEMS_REQUIRED("kitchen.items.required"),
    KITCHEN_ITEM_QUANTITY_INVALID("kitchen.item.quantity.invalid"),
    KITCHEN_TRANSITION_INVALID("kitchen.transition.invalid"),
    KITCHEN_CANCEL_NOT_ALLOWED("kitchen.cancel.not_allowed"),
    VALIDATION_FAILED("kitchen.validation_failed");

    private final String code;

    KitchenErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
