package com.pizzify.delivery.domain.validator;

import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class DeliveryValidator extends Validator {

    private final Delivery delivery;

    public DeliveryValidator(final Delivery delivery, final ValidationHandler handler) {
        super(handler);
        this.delivery = delivery;
    }

    @Override
    public void validate() {
        addErrorIf(
            delivery.getAddress() == null,
            DeliveryErrorCodes.DELIVERY_ADDRESS_REQUIRED,
            "O endereço de entrega é obrigatório.",
            "address"
        );
        addErrorIf(
            delivery.getContact() == null,
            DeliveryErrorCodes.DELIVERY_CONTACT_REQUIRED,
            "O contato do cliente é obrigatório.",
            "contact"
        );
    }
}
