package com.pizzify.product.domain.valueobject;

import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Preço de um produto: valor monetário positivo com no máximo 2 casas decimais (PRICE-001).
 */
public final class Price extends ValueObject {

    private static final String FIELD = "price";
    private static final int SCALE = 2;

    private final BigDecimal amount;

    private Price(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Cria um preço válido ou recusa.
     *
     * @throws DomainException quando o valor falta, não é positivo ou excede 2 casas decimais.
     */
    public static Price of(final BigDecimal raw) {
        if (raw == null) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_PRICE_REQUIRED, "Preço é obrigatório.", FIELD));
        }
        if (raw.scale() > SCALE) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_PRICE_INVALID, "Preço deve ter no máximo 2 casas decimais.", FIELD));
        }
        if (raw.signum() <= 0) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_PRICE_INVALID, "Preço deve ser maior que zero.", FIELD));
        }
        return new Price(raw.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    /** Reconstitui um preço já válido (ex.: vindo da persistência), sem validar. */
    public static Price ofTrusted(final BigDecimal value) {
        return new Price(value == null ? null : value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Price other)) {
            return false;
        }
        return amount == null ? other.amount == null : amount.compareTo(other.amount) == 0;
    }

    @Override
    public int hashCode() {
        return amount == null ? 0 : amount.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return String.valueOf(amount);
    }
}
