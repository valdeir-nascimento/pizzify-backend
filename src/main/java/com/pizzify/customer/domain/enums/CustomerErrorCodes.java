package com.pizzify.customer.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum CustomerErrorCodes implements ErrorCode {

    NOT_FOUND("customer.not_found"),
    EMAIL_DUPLICATED("customer.email.duplicated"),
    ALREADY_INACTIVE("customer.already_inactive"),
    INACTIVE("customer.inactive"),
    VALIDATION_FAILED("customer.validation_failed"),
    ADDRESS_NOT_FOUND("address.not_found"),
    ADDRESS_LAST_REMAINING("address.last_remaining"),
    CEP_NOT_FOUND("cep.not_found"),
    CEP_LOOKUP_UNAVAILABLE("cep.lookup_unavailable"),
    NAME_REQUIRED("customer.name.required"),
    NAME_LENGTH("customer.name.length"),
    EMAIL_REQUIRED("customer.email.required"),
    EMAIL_INVALID("customer.email.invalid"),
    PHONE_REQUIRED("customer.phone.required"),
    PHONE_INVALID("customer.phone.invalid"),
    ADDRESS_REQUIRED("customer.address.required"),
    ADDR_STREET_REQUIRED("address.street.required"),
    ADDR_NUMBER_REQUIRED("address.number.required"),
    ADDR_DISTRICT_REQUIRED("address.district.required"),
    ADDR_CITY_REQUIRED("address.city.required"),
    ADDR_STATE_REQUIRED("address.state.required"),
    ADDR_STATE_INVALID("address.state.invalid"),
    ADDR_ZIP_REQUIRED("address.zipcode.required"),
    ADDR_ZIP_INVALID("address.zipcode.invalid");

    private final String code;

    CustomerErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
