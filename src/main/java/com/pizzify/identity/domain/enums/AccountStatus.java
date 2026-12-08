package com.pizzify.identity.domain.enums;

/**
 * Estado de uma conta de acesso. {@code ACTIVE} autentica; {@code INACTIVE} não autentica (reversível
 * por reativação). A transição é validada no agregado {@code Account}.
 */
public enum AccountStatus {

    ACTIVE,
    INACTIVE;

    public boolean isActive() {
        return this == ACTIVE;
    }
}
