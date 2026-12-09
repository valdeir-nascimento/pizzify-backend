package com.pizzify.delivery.domain.aggregate;

import com.pizzify.delivery.domain.validator.CourierValidator;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.util.Objects;

/**
 * Entregador da equipe de logística. Agregado pequeno e independente da {@link Delivery} (referenciado por
 * {@code courierId}). Só entregadores ativos podem ser atribuídos a um despacho/reespacho (regra de
 * atribuição no serviço de domínio).
 */
public final class Courier extends AggregateRoot<CourierId> {

    private String name;
    private String phone;
    private boolean active;

    Courier(final CourierId id, final String name, final String phone, final boolean active) {
        super(id);
        this.name = name;
        this.phone = phone;
        this.active = active;
    }

    /**
     * Cria um entregador ativo e válido a partir dos dados brutos.
     *
     * @throws DomainException quando algum campo é inválido; as violações vêm acumuladas num
     *                         {@link Notification}.
     */
    public static Courier register(final String name, final String phone) {
        final Courier courier = Courier.builder()
            .id(CourierId.newId())
            .name(trimmed(name))
            .phone(trimmed(phone))
            .active(true)
            .build();

        final Notification notification = Notification.create();
        courier.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return courier;
    }

    /**
     * Ponto único de montagem do agregado, via {@link CourierBuilder}. O {@code build()} reconstitui sem
     * validar (confia nos dados); as fábricas de negócio ({@link #register}) montam por aqui e então validam.
     */
    public static CourierBuilder builder() {
        return new CourierBuilder();
    }

    /**
     * Desativa o entregador (remoção lógica). Idempotente: desativar um já inativo não é erro.
     */
    public void deactivate() {
        this.active = false;
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new CourierValidator(this, handler).validate();
    }

    private static String trimmed(final String value) {
        return value == null ? null : value.trim();
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
