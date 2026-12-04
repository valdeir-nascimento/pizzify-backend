package com.pizzify.customer.domain.aggregate;

import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.customer.domain.validator.DeliveryAddressValidator;
import com.pizzify.shared.domain.common.Entity;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.util.Locale;

public final class DeliveryAddress extends Entity<AddressId> {

    private final String street;
    private final String number;
    private final String complement;
    private final String district;
    private final String city;
    private final String state;
    private final String zipCode;

    /**
     * Indica se este é o endereço padrão do cliente. Não é final: o agregado {@link Customer} promove
     * e rebaixa o padrão ao gerir a coleção, mantendo exatamente um padrão por cliente.
     */
    private boolean isDefault;

    private DeliveryAddress(
        final AddressId id,
        final String street,
        final String number,
        final String complement,
        final String district,
        final String city,
        final String state,
        final String zipCode,
        final boolean isDefault
    ) {
        super(id);
        this.street = street;
        this.number = number;
        this.complement = complement;
        this.district = district;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.isDefault = isDefault;
    }

    /**
     * Cria um endereço válido com um novo {@link AddressId}, reunindo as violações de todos os campos.
     * Nasce não-padrão; cabe ao agregado decidir se vira padrão (ex.: primeiro endereço do cliente).
     *
     * @throws NotificationException quando algum campo falta ou sai do formato
     */
    public static DeliveryAddress of(final DeliveryAddressData data) {
        return validated(AddressId.newId(), data, false);
    }

    /**
     * Cria um endereço válido preservando o {@link AddressId} informado e o indicador de padrão (uso
     * na atualização, para manter a identidade estável do endereço — FR-002).
     *
     * @throws NotificationException quando algum campo falta ou sai do formato
     */
    public static DeliveryAddress of(final AddressId id, final DeliveryAddressData data, final boolean isDefault) {
        return validated(id, data, isDefault);
    }

    public static DeliveryAddress reconstitute(
        final AddressId id,
        final String street,
        final String number,
        final String complement,
        final String district,
        final String city,
        final String state,
        final String zipCode,
        final boolean isDefault
    ) {
        return new DeliveryAddress(id, street, number, complement, district, city, state, zipCode, isDefault);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new DeliveryAddressValidator(this, handler).validate();
    }

    void markAsDefault() {
        this.isDefault = true;
    }

    void unmarkAsDefault() {
        this.isDefault = false;
    }

    private static DeliveryAddress validated(final AddressId id, final DeliveryAddressData data, final boolean isDefault) {
        final DeliveryAddress address = new DeliveryAddress(
            id,
            blankToNull(data.street()),
            blankToNull(data.number()),
            blankToNull(data.complement()),
            blankToNull(data.district()),
            blankToNull(data.city()),
            upperOrNull(data.state()),
            blankToNull(data.zipCode()),
            isDefault
        );

        final Notification notification = Notification.create();
        address.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return address;
    }

    private static String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String upperOrNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    public String getStreet() {
        return street;
    }

    public String getNumber() {
        return number;
    }

    public String getComplement() {
        return complement;
    }

    public String getDistrict() {
        return district;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public boolean isDefault() {
        return isDefault;
    }
}
