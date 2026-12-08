package com.pizzify.identity.domain.enums;

import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Papéis de acesso do Pizzify. Distinguem clientes de membros da equipe e dirigem a autorização
 * (coarse) por rota na camada de segurança transversal. {@code ADMIN} tem acesso pleno.
 *
 * <p>A autoridade correspondente no Spring Security é {@code ROLE_<NOME>} ({@link #authority()}).
 */
public enum Role {

    CUSTOMER,
    ATTENDANT,
    KITCHEN,
    DELIVERY,
    MANAGER,
    ADMIN;

    /**
     * Nome da autoridade usada pelo Spring Security ({@code hasRole("X")} ⇒ autoridade {@code ROLE_X}).
     */
    public String authority() {
        return "ROLE_" + name();
    }

    /**
     * Resolve um papel a partir do nome (case-insensitive).
     *
     * @throws DomainException quando o nome é branco ({@code identity.role.required}) ou desconhecido
     *                         ({@code identity.role.invalid}).
     */
    public static Role from(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.ROLE_REQUIRED, "O papel é obrigatório.", "roles"));
        }
        try {
            return Role.valueOf(raw.trim().toUpperCase());
        } catch (final IllegalArgumentException ex) {
            throw DomainException.with(ErrorMessage.of(
                IdentityErrorCodes.ROLE_INVALID, "Papel inválido: " + raw + ".", "roles"));
        }
    }
}
