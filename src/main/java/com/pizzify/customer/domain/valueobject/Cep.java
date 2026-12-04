package com.pizzify.customer.domain.valueobject;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Objects;

/**
 * CEP (código postal) válido e normalizado: exatamente 8 dígitos, sem máscara.
 *
 * <p>Usado como entrada da consulta de endereço (feature 003). Reutiliza os códigos de validação de
 * CEP já definidos para o endereço de entrega, mantendo um vocabulário de erro único.
 */
public final class Cep extends ValueObject {

    private static final String FIELD = "zipCode";
    private static final int DIGITS = 8;

    private final String value;

    private Cep(final String value) {
        this.value = value;
    }

    /**
     * Cria um CEP válido a partir de um valor bruto (com ou sem máscara), normalizando para 8 dígitos.
     *
     * @throws DomainException quando o CEP falta ou não tem 8 dígitos (recusa antes de acionar a fonte
     *                         externa — FR-002)
     */
    public static Cep of(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(
                ErrorMessage.of(CustomerErrorCodes.ADDR_ZIP_REQUIRED, "CEP é obrigatório.", FIELD));
        }
        final String normalized = raw.replaceAll("\\D", "");
        if (normalized.length() != DIGITS) {
            throw DomainException.with(
                ErrorMessage.of(CustomerErrorCodes.ADDR_ZIP_INVALID, "CEP inválido.", FIELD));
        }
        return new Cep(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cep other)) {
            return false;
        }
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
