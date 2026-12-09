package com.pizzify.customer.domain.aggregate;

public final class DeliveryAddressBuilder {
    private AddressId id;
    private String street;
    private String number;
    private String complement;
    private String district;
    private String city;
    private String state;
    private String zipCode;
    private boolean isDefault;

    DeliveryAddressBuilder() {
    }

    public DeliveryAddressBuilder id(final AddressId id) {
        this.id = id;
        return this;
    }

    public DeliveryAddressBuilder street(final String street) {
        this.street = street;
        return this;
    }

    public DeliveryAddressBuilder number(final String number) {
        this.number = number;
        return this;
    }

    public DeliveryAddressBuilder complement(final String complement) {
        this.complement = complement;
        return this;
    }

    public DeliveryAddressBuilder district(final String district) {
        this.district = district;
        return this;
    }

    public DeliveryAddressBuilder city(final String city) {
        this.city = city;
        return this;
    }

    public DeliveryAddressBuilder state(final String state) {
        this.state = state;
        return this;
    }

    public DeliveryAddressBuilder zipCode(final String zipCode) {
        this.zipCode = zipCode;
        return this;
    }

    public DeliveryAddressBuilder isDefault(final boolean isDefault) {
        this.isDefault = isDefault;
        return this;
    }

    public DeliveryAddress build() {
        return new DeliveryAddress(
            id,
            street,
            number,
            complement,
            district,
            city,
            state,
            zipCode,
            isDefault
        );
    }
}
