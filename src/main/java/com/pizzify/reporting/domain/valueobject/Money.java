package com.pizzify.reporting.domain.valueobject;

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
     * Normaliza para escala 2 (HALF_UP). Os valores chegam da persistência das fontes (já válidos),
     * por isso é tolerante — só recusa nulo e negativo.
     */
    public static Money of(final BigDecimal raw) {
        if (raw == null) {
            throw new IllegalArgumentException("amount é obrigatório");
        }
        if (raw.signum() < 0) {
            throw new IllegalArgumentException("amount não pode ser negativo");
        }
        return new Money(raw.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    public Money add(final Money other) {
        return new Money(amount.add(other.amount).setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Subtrai com piso em zero: o resultado nunca é negativo (faturamento líquido ≥ 0).
     */
    public Money subtract(final Money other) {
        final BigDecimal result = amount.subtract(other.amount);
        return new Money(result.signum() < 0 ? BigDecimal.ZERO.setScale(SCALE) : result.setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Divide por um inteiro (ticket médio). Divisor zero devolve {@link #zero()} (sem divisão por zero).
     */
    public Money divide(final long divisor) {
        if (divisor == 0) {
            return zero();
        }
        return new Money(amount.divide(BigDecimal.valueOf(divisor), SCALE, RoundingMode.HALF_UP));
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
