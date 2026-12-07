package com.pizzify.inventory.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Quantity extends ValueObject {

    private static final int SCALE = 3;

    public static final Quantity ZERO = new Quantity(BigDecimal.ZERO.setScale(SCALE, RoundingMode.UNNECESSARY));

    private final BigDecimal value;

    private Quantity(final BigDecimal value) {
        this.value = value;
    }

    /**
     * Cria uma quantidade normalizada para escala 3.
     *
     * @throws IllegalArgumentException quando {@code raw} é nulo, negativo ou tem mais de 3 casas decimais.
     */
    public static Quantity of(final BigDecimal raw) {
        if (raw == null) {
            throw new IllegalArgumentException("quantidade é obrigatória");
        }
        if (raw.scale() > SCALE) {
            throw new IllegalArgumentException("quantidade deve ter no máximo 3 casas decimais");
        }
        if (raw.signum() < 0) {
            throw new IllegalArgumentException("quantidade não pode ser negativa");
        }
        return new Quantity(raw.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    /**
     * Reconstitui uma quantidade já válida (ex.: vinda da persistência), sem validar. Admite valor
     * negativo (saldo em ruptura).
     */
    public static Quantity ofTrusted(final BigDecimal raw) {
        return new Quantity(raw.setScale(SCALE, RoundingMode.HALF_UP));
    }

    public Quantity add(final Quantity other) {
        return new Quantity(value.add(other.value).setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Subtrai {@code other}, <b>sem</b> piso: o resultado pode ser negativo (detectável por
     * {@link #isNegative()}).
     */
    public Quantity subtract(final Quantity other) {
        return new Quantity(value.subtract(other.value).setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Multiplica pela quantidade de unidades (ficha técnica × unidades do produto no pedido).
     */
    public Quantity multiply(final int factor) {
        return new Quantity(value.multiply(BigDecimal.valueOf(factor)).setScale(SCALE, RoundingMode.HALF_UP));
    }

    public boolean isNegative() {
        return value.signum() < 0;
    }

    public boolean isZero() {
        return value.signum() == 0;
    }

    public boolean isPositive() {
        return value.signum() > 0;
    }

    public boolean isLessThan(final Quantity other) {
        return value.compareTo(other.value) < 0;
    }

    public BigDecimal amount() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Quantity other)) {
            return false;
        }
        return value.compareTo(other.value) == 0;
    }

    @Override
    public int hashCode() {
        return value.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }
}
