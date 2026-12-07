package com.pizzify.inventory.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum InventoryErrorCodes implements ErrorCode {

    INVENTORY_ITEM_NOT_FOUND("inventory.item.not_found"),
    INVENTORY_ITEM_NAME_DUPLICATE("inventory.item.name.duplicate"),
    INVENTORY_ITEM_UNIT_LOCKED("inventory.item.unit.locked"),
    INVENTORY_ITEM_INACTIVE("inventory.item.inactive"),
    INVENTORY_ITEM_NAME_REQUIRED("inventory.item.name.required"),
    INVENTORY_ITEM_UNIT_REQUIRED("inventory.item.unit.required"),
    INVENTORY_ITEM_MINIMUM_INVALID("inventory.item.minimum.invalid"),
    INVENTORY_MOVEMENT_QUANTITY_INVALID("inventory.movement.quantity.invalid"),
    INVENTORY_STOCK_INSUFFICIENT("inventory.stock.insufficient"),
    INVENTORY_RECIPE_PRODUCT_NOT_FOUND("inventory.recipe.product.not_found"),
    INVENTORY_RECIPE_ITEM_INVALID("inventory.recipe.item.invalid"),
    INVENTORY_RECIPE_NOT_FOUND("inventory.recipe.not_found"),
    INVENTORY_ORDER_NOT_FOUND("inventory.order.not_found"),
    INVENTORY_CONSUMPTION_ALREADY_EXISTS("inventory.consumption.already_exists"),
    INVENTORY_CONSUMPTION_NOT_FOUND("inventory.consumption.not_found"),
    INVENTORY_VALIDATION_FAILED("inventory.validation_failed");

    private final String code;

    InventoryErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
