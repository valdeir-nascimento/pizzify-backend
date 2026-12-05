package com.pizzify.order.domain.validator;

import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderItem;
import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class OrderValidator extends Validator {

    private final Order order;

    public OrderValidator(final Order order, final ValidationHandler handler) {
        super(handler);
        this.order = order;
    }

    @Override
    public void validate() {
        validateItems();
        validateDeliveryType();
        validateTypeAddressCoherence();
    }

    private void validateItems() {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            addError(OrderErrorCodes.ORDER_ITEMS_REQUIRED, "O pedido deve conter ao menos um item.", "items");
            return;
        }
        for (final OrderItem item : order.getItems()) {
            addErrorIf(
                item.getQuantity() < 1,
                OrderErrorCodes.ORDER_ITEM_QUANTITY_INVALID,
                "A quantidade de cada item deve ser no mínimo 1.",
                "items"
            );
        }
    }

    private void validateDeliveryType() {
        addErrorIf(
            order.getDeliveryType() == null,
            OrderErrorCodes.ORDER_DELIVERY_TYPE_REQUIRED,
            "Tipo de entrega é obrigatório.",
            "deliveryType"
        );
    }

    private void validateTypeAddressCoherence() {
        final DeliveryType type = order.getDeliveryType();
        if (type == null) {
            return;
        }
        if (type == DeliveryType.DELIVERY) {
            addErrorIf(
                order.getDeliveryAddress() == null,
                OrderErrorCodes.ORDER_ADDRESS_REQUIRED,
                "Pedido de entrega exige um endereço.",
                "addressId"
            );
        } else {
            addErrorIf(
                order.getDeliveryAddress() != null,
                OrderErrorCodes.ORDER_ADDRESS_NOT_ALLOWED,
                "Pedido de retirada não admite endereço de entrega.",
                "addressId"
            );
        }
    }
}
