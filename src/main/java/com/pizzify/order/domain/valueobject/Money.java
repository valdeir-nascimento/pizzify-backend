package com.pizzify.order.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money extends ValueObject {

    private static final int SCALE = 2;

    private final BigDecimal amount;

    private Money(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Cria um valor monetário normalizado para escala 2.
     *
     * @throws IllegalArgumentException quando {@code raw} é nulo, negativo ou tem mais de 2 casas decimais.
     */
    public static Money of(final BigDecimal raw) {
        if (raw == null) {
            throw new IllegalArgumentException("amount é obrigatório");
        }
        if (raw.scale() > SCALE) {
            throw new IllegalArgumentException("amount deve ter no máximo 2 casas decimais");
        }
        if (raw.signum() < 0) {
            throw new IllegalArgumentException("amount não pode ser negativo");
        }
        return new Money(raw.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    /**
     * Reconstitui um valor já válido (ex.: vindo da persistência), sem validar.
     */
    public static Money ofTrusted(final BigDecimal value) {
        return new Money(value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    public Money multiply(final int quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)).setScale(SCALE, RoundingMode.HALF_UP));
    }

    public Money add(final Money other) {
        return new Money(amount.add(other.amount).setScale(SCALE, RoundingMode.HALF_UP));
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money other)) {
            return false;
        }
        return amount.compareTo(other.amount) == 0;
    }

    @Override
    public int hashCode() {
        return amount.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
