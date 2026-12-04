package com.pizzify.customer.domain.validator;

import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class CustomerValidator extends Validator {

    private static final int NAME_MIN = 2;
    private static final int NAME_MAX = 150;

    private final Customer customer;

    public CustomerValidator(final Customer customer, final ValidationHandler handler) {
        super(handler);
        this.customer = customer;
    }

    @Override
    public void validate() {
        validateName();
        validateAddresses();
    }

    private void validateName() {
        final String name = customer.getName();
        if (name == null || name.isBlank()) {
            addError(CustomerErrorCodes.NAME_REQUIRED, "Nome é obrigatório.", "name");
            return;
        }

        final int length = name.trim().length();
        addErrorIf(
            length < NAME_MIN || length > NAME_MAX,
            CustomerErrorCodes.NAME_LENGTH,
            "Nome deve ter entre %d e %d caracteres.".formatted(NAME_MIN, NAME_MAX),
            "name"
        );
    }

    private void validateAddresses() {
        addErrorIf(
            customer.getAddresses().isEmpty(),
            CustomerErrorCodes.ADDRESS_REQUIRED,
            "Ao menos um endereço de entrega é obrigatório.",
            "addresses"
        );
    }
}
