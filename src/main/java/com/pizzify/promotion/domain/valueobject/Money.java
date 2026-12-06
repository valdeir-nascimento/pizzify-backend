package com.pizzify.promotion.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money extends ValueObject {

    private static final int SCALE = 2;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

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

    /**
     * Percentual sobre este valor: {@code amount × percent ÷ 100}, escala 2, {@code HALF_UP}.
     */
    public Money percentage(final BigDecimal percent) {
        return new Money(amount.multiply(percent).divide(HUNDRED, SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Menor entre os dois valores (usado para limitar o desconto ao total do pedido).
     */
    public Money min(final Money other) {
        return amount.compareTo(other.amount) <= 0 ? this : other;
    }

    /**
     * Subtrai {@code other}, com piso em zero: o total final nunca fica negativo.
     */
    public Money subtract(final Money other) {
        final BigDecimal result = amount.subtract(other.amount);
        return new Money((result.signum() < 0 ? BigDecimal.ZERO : result).setScale(SCALE, RoundingMode.HALF_UP));
    }

    public boolean isGreaterThanOrEqualTo(final Money other) {
        return amount.compareTo(other.amount) >= 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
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
