package com.pizzify.customer.domain.validator;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.aggregate.DeliveryAddress;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

import java.util.regex.Pattern;

public class DeliveryAddressValidator extends Validator {

    private static final Pattern STATE_PATTERN = Pattern.compile("^[A-Z]{2}$");
    private static final int ZIP_DIGITS = 8;

    private final DeliveryAddress address;

    public DeliveryAddressValidator(final DeliveryAddress address, final ValidationHandler handler) {
        super(handler);
        this.address = address;
    }

    @Override
    public void validate() {
        addErrorIf(address.getStreet() == null, CustomerErrorCodes.ADDR_STREET_REQUIRED, "Logradouro é obrigatório.", "street");
        addErrorIf(address.getNumber() == null, CustomerErrorCodes.ADDR_NUMBER_REQUIRED, "Número é obrigatório.", "number");
        addErrorIf(address.getDistrict() == null, CustomerErrorCodes.ADDR_DISTRICT_REQUIRED, "Bairro é obrigatório.", "district");
        addErrorIf(address.getCity() == null, CustomerErrorCodes.ADDR_CITY_REQUIRED, "Cidade é obrigatória.", "city");
        validateState();
        validateZipCode();
    }

    private void validateState() {
        final String state = address.getState();
        if (state == null) {
            addError(CustomerErrorCodes.ADDR_STATE_REQUIRED, "UF é obrigatória.", "state");
        } else {
            addErrorIf(!STATE_PATTERN.matcher(state).matches(), CustomerErrorCodes.ADDR_STATE_INVALID, "UF deve ter 2 letras.", "state");
        }
    }

    private void validateZipCode() {
        final String zipCode = address.getZipCode();
        if (zipCode == null) {
            addError(CustomerErrorCodes.ADDR_ZIP_REQUIRED, "CEP é obrigatório.", "zipCode");
        } else {
            addErrorIf(zipCode.replaceAll("\\D", "").length() != ZIP_DIGITS, CustomerErrorCodes.ADDR_ZIP_INVALID, "CEP inválido.", "zipCode");
        }
    }
}
