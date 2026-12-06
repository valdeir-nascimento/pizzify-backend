package com.pizzify.promotion.domain.valueobject;

import com.pizzify.promotion.domain.enums.DiscountType;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Discount extends ValueObject {

    private static final String FIELD = "discountValue";
    private static final int SCALE = 2;
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final DiscountType type;
    private final BigDecimal value;

    private Discount(final DiscountType type, final BigDecimal value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Fábrica a partir do tipo + valor brutos (ex.: vindos do comando de criação).
     *
     * @throws DomainException quando o tipo é nulo ou o valor está fora da faixa do tipo.
     */
    public static Discount of(final DiscountType type, final BigDecimal value) {
        if (type == null) {
            throw invalid("Tipo de desconto é obrigatório.");
        }
        return switch (type) {
            case PERCENTAGE -> percentage(value);
            case FIXED_AMOUNT -> fixed(value);
        };
    }

    /**
     * Desconto percentual: exige valor em [1, 100].
     */
    public static Discount percentage(final BigDecimal value) {
        if (value == null || value.compareTo(ONE) < 0 || value.compareTo(HUNDRED) > 0) {
            throw invalid("Desconto percentual deve estar entre 1 e 100.");
        }
        return new Discount(DiscountType.PERCENTAGE, value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Desconto de valor fixo: exige valor positivo e com no máximo 2 casas decimais.
     */
    public static Discount fixed(final BigDecimal value) {
        if (value == null || value.signum() <= 0 || value.scale() > SCALE) {
            throw invalid("Desconto de valor fixo deve ser positivo.");
        }
        return new Discount(DiscountType.FIXED_AMOUNT, value.setScale(SCALE, RoundingMode.UNNECESSARY));
    }

    /**
     * Reconstitui um desconto já válido (ex.: vindo da persistência), sem revalidar.
     */
    public static Discount reconstitute(final DiscountType type, final BigDecimal value) {
        return new Discount(type, value.setScale(SCALE, RoundingMode.HALF_UP));
    }

    /**
     * Calcula o desconto sobre o total, limitado a ele (o desconto nunca excede o total).
     */
    public Money computeOn(final Money orderTotal) {
        final Money raw = switch (type) {
            case PERCENTAGE -> orderTotal.percentage(value);
            case FIXED_AMOUNT -> Money.of(value);
        };
        return raw.min(orderTotal);
    }

    public DiscountType type() {
        return type;
    }

    public BigDecimal value() {
        return value;
    }

    private static DomainException invalid(final String message) {
        return DomainException.with(ErrorMessage.of(PromotionErrorCodes.DISCOUNT_INVALID, message, FIELD));
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Discount other)) {
            return false;
        }
        return type == other.type && value.compareTo(other.value) == 0;
    }

    @Override
    public int hashCode() {
        return type.hashCode() * 31 + value.stripTrailingZeros().hashCode();
    }
}
