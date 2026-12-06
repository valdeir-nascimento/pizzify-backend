package com.pizzify.delivery.domain.validator;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class CourierValidator extends Validator {

    private static final int PHONE_MIN_DIGITS = 10;
    private static final int PHONE_MAX_DIGITS = 13;

    private final Courier courier;

    public CourierValidator(final Courier courier, final ValidationHandler handler) {
        super(handler);
        this.courier = courier;
    }

    @Override
    public void validate() {
        validateName();
        validatePhone();
    }

    private void validateName() {
        final String name = courier.getName();
        addErrorIf(
            name == null || name.isBlank(),
            DeliveryErrorCodes.COURIER_NAME_REQUIRED,
            "Nome do entregador é obrigatório.",
            "name"
        );
    }

    private void validatePhone() {
        final String phone = courier.getPhone();
        if (phone == null || phone.isBlank()) {
            addError(DeliveryErrorCodes.COURIER_PHONE_INVALID, "Telefone do entregador é obrigatório.", "phone");
            return;
        }
        final int digits = phone.replaceAll("\\D", "").length();
        addErrorIf(
            digits < PHONE_MIN_DIGITS || digits > PHONE_MAX_DIGITS,
            DeliveryErrorCodes.COURIER_PHONE_INVALID,
            "Telefone do entregador inválido.",
            "phone"
        );
    }
}
