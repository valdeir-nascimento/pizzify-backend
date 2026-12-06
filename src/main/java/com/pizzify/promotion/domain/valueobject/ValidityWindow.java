package com.pizzify.promotion.domain.valueobject;

import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.time.Instant;
import java.util.Objects;

public final class ValidityWindow extends ValueObject {

    private static final String FIELD = "validUntil";

    private final Instant startsAt;
    private final Instant endsAt;

    private ValidityWindow(final Instant startsAt, final Instant endsAt) {
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    /**
     * Cria a janela exigindo {@code endsAt} após {@code startsAt}.
     *
     * @throws DomainException quando algum instante é nulo ou {@code endsAt} não é posterior a {@code startsAt}.
     */
    public static ValidityWindow of(final Instant startsAt, final Instant endsAt) {
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.VALIDITY_WINDOW_INVALID,
                "A data final da validade deve ser posterior à inicial.", FIELD));
        }
        return new ValidityWindow(startsAt, endsAt);
    }

    /**
     * Reconstitui uma janela já válida (ex.: vinda da persistência), sem revalidar.
     */
    public static ValidityWindow reconstitute(final Instant startsAt, final Instant endsAt) {
        return new ValidityWindow(startsAt, endsAt);
    }

    /**
     * Verifica se {@code now} está dentro da janela (bordas inclusivas).
     */
    public boolean contains(final Instant now) {
        return !now.isBefore(startsAt) && !now.isAfter(endsAt);
    }

    /**
     * Deriva a vigência em relação a {@code now}: {@code FUTURE}, {@code CURRENT} ou {@code EXPIRED}.
     */
    public CouponValidity validityAt(final Instant now) {
        if (now.isBefore(startsAt)) {
            return CouponValidity.FUTURE;
        }
        if (now.isAfter(endsAt)) {
            return CouponValidity.EXPIRED;
        }
        return CouponValidity.CURRENT;
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ValidityWindow other)) {
            return false;
        }
        return startsAt.equals(other.startsAt) && endsAt.equals(other.endsAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startsAt, endsAt);
    }
}
