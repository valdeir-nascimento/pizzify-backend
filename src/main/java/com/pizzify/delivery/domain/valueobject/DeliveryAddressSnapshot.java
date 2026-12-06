package com.pizzify.delivery.domain.valueobject;

import com.pizzify.delivery.domain.gateway.view.AddressView;
import com.pizzify.shared.domain.common.ValueObject;

import java.util.Objects;

/**
 * Cópia imutável do endereço de entrega no momento do registro da entrega (DEL-SNAP-001). Copiada do
 * snapshot que o próprio pedido já guarda; mudanças posteriores no cadastro do cliente não a afetam.
 */
public final class DeliveryAddressSnapshot extends ValueObject {

    private final String street;
    private final String number;
    private final String complement;
    private final String district;
    private final String city;
    private final String state;
    private final String zipCode;

    private DeliveryAddressSnapshot(
        final String street,
        final String number,
        final String complement,
        final String district,
        final String city,
        final String state,
        final String zipCode
    ) {
        this.street = street;
        this.number = number;
        this.complement = complement;
        this.district = district;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    /**
     * Monta o snapshot a partir do endereço do pedido trazido pela ACL.
     */
    public static DeliveryAddressSnapshot of(final AddressView address) {
        return new DeliveryAddressSnapshot(
            address.street(),
            address.number(),
            address.complement(),
            address.district(),
            address.city(),
            address.state(),
            address.zipCode()
        );
    }

    /**
     * Reconstitui um snapshot já persistido, sem validar.
     */
    public static DeliveryAddressSnapshot reconstitute(
        final String street,
        final String number,
        final String complement,
        final String district,
        final String city,
        final String state,
        final String zipCode
    ) {
        return new DeliveryAddressSnapshot(
            street,
            number,
            complement,
            district,
            city,
            state,
            zipCode
        );
    }

    public String street() {
        return street;
    }

    public String number() {
        return number;
    }

    public String complement() {
        return complement;
    }

    public String district() {
        return district;
    }

    public String city() {
        return city;
    }

    public String state() {
        return state;
    }

    public String zipCode() {
        return zipCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryAddressSnapshot other)) {
            return false;
        }
        return Objects.equals(street, other.street)
            && Objects.equals(number, other.number)
            && Objects.equals(complement, other.complement)
            && Objects.equals(district, other.district)
            && Objects.equals(city, other.city)
            && Objects.equals(state, other.state)
            && Objects.equals(zipCode, other.zipCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, number, complement, district, city, state, zipCode);
    }
}
