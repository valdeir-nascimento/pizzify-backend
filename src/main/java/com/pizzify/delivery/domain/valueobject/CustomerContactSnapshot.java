package com.pizzify.delivery.domain.valueobject;

import com.pizzify.delivery.domain.gateway.view.ContactView;
import com.pizzify.shared.domain.common.ValueObject;

import java.util.Objects;

/**
 * Cópia imutável do contato do cliente (nome, telefone) no momento do registro da entrega (DEL-SNAP-001).
 */
public final class CustomerContactSnapshot extends ValueObject {

    private final String name;
    private final String phone;

    private CustomerContactSnapshot(final String name, final String phone) {
        this.name = name;
        this.phone = phone;
    }

    /**
     * Monta o snapshot a partir do contato do pedido trazido pela ACL.
     */
    public static CustomerContactSnapshot of(final ContactView contact) {
        return new CustomerContactSnapshot(contact.name(), contact.phone());
    }

    /**
     * Reconstitui um snapshot já persistido, sem validar.
     */
    public static CustomerContactSnapshot reconstitute(final String name, final String phone) {
        return new CustomerContactSnapshot(name, phone);
    }

    public String name() {
        return name;
    }

    public String phone() {
        return phone;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CustomerContactSnapshot other)) {
            return false;
        }
        return Objects.equals(name, other.name) && Objects.equals(phone, other.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, phone);
    }
}
