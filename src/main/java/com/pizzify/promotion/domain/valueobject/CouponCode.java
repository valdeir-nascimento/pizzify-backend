package com.pizzify.promotion.domain.valueobject;

import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

public final class CouponCode extends ValueObject {

    private static final String FIELD = "code";

    private final String value;

    private CouponCode(final String value) {
        this.value = value;
    }

    /**
     * Normaliza o código bruto (trim + uppercase) e recusa valor vazio/em branco.
     *
     * @throws DomainException quando o código é nulo ou fica vazio após normalizar.
     */
    public static CouponCode of(final String raw) {
        final String normalized = raw == null ? "" : raw.trim().toUpperCase();
        if (normalized.isEmpty()) {
            throw DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.CODE_REQUIRED, "Código do cupom é obrigatório.", FIELD));
        }
        return new CouponCode(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CouponCode other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
