package com.pizzify.payment.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Valor monetário do contexto {@code payment} (escala 2). VO imutável, com igualdade por valor.
 * Espelha o {@code Money} homônimo de {@code promotion}/{@code order} (cada contexto tem o seu —
 * isolamento), mas aqui {@link #subtract(Money)} <b>não</b> aplica piso em zero: o resultado pode ser
 * negativo e é detectado por {@link #isNegative()}, para que o {@code ChargeResolutionService} recuse
 * defensivamente um líquido negativo ({@code payment.amount.invalid}).
 */
public final class Money extends ValueObject {

    private static final int SCALE = 2;

    public static final Money ZERO = new Money(BigDecimal.ZERO.setScale(SCALE, RoundingMode.UNNECESSARY));

    private final BigDecimal amount;

    private Money(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Cria um valor monetário normalizado para escala 2.
     *
     * @throws IllegalArgumentException quando {@code raw} é nulo ou tem mais de 2 casas decimais.
     */
    public static Money of(final BigDecimal raw) {
        if (raw == null) {
            throw new IllegalArgumentException("amount é obrigatório");
        }
        if (raw.scale() > SCALE) {
            throw new IllegalArgumentException("amount deve ter no máximo 2 casas decimais");
        }
        return new Money(raw.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    /**
     * Reconstitui um valor já válido (ex.: vindo da persistência), sem validar.
     */
    public static Money ofTrusted(final BigDecimal value) {
        return new Money(value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Subtrai {@code other}, <b>sem</b> piso: o resultado pode ser negativo (detectável por
     * {@link #isNegative()}).
     */
    public Money subtract(final Money other) {
        return new Money(amount.subtract(other.amount).setScale(SCALE, RoundingMode.HALF_UP));
    }

    public boolean isNegative() {
        return amount.signum() < 0;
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
