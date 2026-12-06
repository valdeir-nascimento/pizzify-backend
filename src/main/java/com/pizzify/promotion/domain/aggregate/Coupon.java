package com.pizzify.promotion.domain.aggregate;

import com.pizzify.promotion.domain.enums.DiscountType;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.validator.CouponValidator;
import com.pizzify.promotion.domain.valueobject.*;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Cupom de desconto: código único normalizado e imutável, um tipo de desconto (percentual ou valor
 * fixo), janela de validade, valor mínimo de pedido e limite de uso opcionais, contador de uso e
 * estado ativo/inativo. Aggregate Root do contexto Promoções.
 *
 * <p>A elegibilidade e o cálculo do desconto vivem em {@link #applyTo(Money, Instant)}; o estado só
 * caminha de ativo para inativo ({@link #deactivate()}), sem reativação (PROMO-LIFE-001).
 */
public final class Coupon extends AggregateRoot<CouponId> {

    private final CouponCode code;
    private String description;
    private Discount discount;
    private ValidityWindow validityWindow;
    private Money minimumOrderTotal;
    private Integer usageLimit;
    private int usageCount;
    private boolean active;
    private final long version;
    private final Instant createdAt;
    private Instant updatedAt;

    private Coupon(
        final CouponId id,
        final CouponCode code,
        final String description,
        final Discount discount,
        final ValidityWindow validityWindow,
        final Money minimumOrderTotal,
        final Integer usageLimit,
        final int usageCount,
        final boolean active,
        final long version,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        super(id);
        this.code = code;
        this.description = description;
        this.discount = discount;
        this.validityWindow = validityWindow;
        this.minimumOrderTotal = minimumOrderTotal;
        this.usageLimit = usageLimit;
        this.usageCount = usageCount;
        this.active = active;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Cria um cupom ativo, com uso 0, a partir dos dados brutos; acumula as violações de todos os
     * campos num único {@link Notification}.
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public static Coupon create(
        final String rawCode,
        final String description,
        final DiscountType discountType,
        final BigDecimal discountValue,
        final Instant validFrom,
        final Instant validUntil,
        final BigDecimal minimumOrderTotal,
        final Integer usageLimit
    ) {
        final Notification notification = Notification.create();
        final CouponCode code = notification.validate(() -> CouponCode.of(rawCode));
        final Discount discount = notification.validate(() -> Discount.of(discountType, discountValue));
        final ValidityWindow window = notification.validate(() -> ValidityWindow.of(validFrom, validUntil));
        final Money minimum = minimumOrderTotal == null ? null : Money.of(minimumOrderTotal);
        final Instant now = Instant.now();

        final Coupon coupon = new Coupon(
            CouponId.newId(),
            code,
            normalizeDescription(description),
            discount,
            window,
            minimum,
            usageLimit,
            0,

            true,
            0L,
            now,
            now
        );

        coupon.validate(notification);
        throwIfInvalid(notification);
        return coupon;
    }

    public static Coupon reconstitute(
        final CouponId id,
        final CouponCode code,
        final String description,
        final Discount discount,
        final ValidityWindow validityWindow,
        final Money minimumOrderTotal,
        final Integer usageLimit,
        final int usageCount,
        final boolean active,
        final long version,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        return new Coupon(
            id,
            code,
            description,
            discount,
            validityWindow,
            minimumOrderTotal,
            usageLimit,
            usageCount,
            active,
            version,
            createdAt,
            updatedAt
        );
    }

    /**
     * Atualiza os campos editáveis (descrição, desconto, janela, mínimo, limite), revalidando. Não
     * altera o {@code code} nem o estado {@code active} (PROMO-LIFE-001).
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public void update(
        final String description,
        final DiscountType discountType,
        final BigDecimal discountValue,
        final Instant validFrom,
        final Instant validUntil,
        final BigDecimal minimumOrderTotal,
        final Integer usageLimit
    ) {
        final Notification notification = Notification.create();
        final Discount newDiscount = notification.validate(() -> Discount.of(discountType, discountValue));
        final ValidityWindow newWindow = notification.validate(() -> ValidityWindow.of(validFrom, validUntil));
        final Money newMinimum = minimumOrderTotal == null ? null : Money.of(minimumOrderTotal);

        this.description = normalizeDescription(description);
        this.discount = newDiscount;
        this.validityWindow = newWindow;
        this.minimumOrderTotal = newMinimum;
        this.usageLimit = usageLimit;
        this.updatedAt = Instant.now();

        validate(notification);
        throwIfInvalid(notification);
    }

    /**
     * Desativa o cupom (definitivo).
     *
     * @throws DomainException quando já está inativo.
     */
    public void deactivate() {
        if (!active) {
            throw DomainException.with(ErrorMessage.of(PromotionErrorCodes.COUPON_ALREADY_INACTIVE, "O cupom já está inativo.", null));
        }
        this.active = false;
        this.updatedAt = Instant.now();
    }

    /**
     * Valida a elegibilidade e, se elegível, calcula o desconto (limitado ao total, piso em zero) e
     * incrementa o uso. Acumula todas as recusas de elegibilidade de uma vez (PROMO-ELIG-001).
     *
     * @throws DomainException quando o cupom não está elegível (inativo, fora da janela, limite
     *                         esgotado ou total abaixo do mínimo).
     */
    public AppliedDiscount applyTo(final Money orderTotal, final Instant now) {
        final Notification notification = Notification.create();
        if (!active) {
            notification.append(ErrorMessage.of(
                PromotionErrorCodes.COUPON_INACTIVE, "O cupom está inativo.", null));
        }
        if (!validityWindow.contains(now)) {
            notification.append(ErrorMessage.of(
                PromotionErrorCodes.COUPON_NOT_IN_VALIDITY_WINDOW, "O cupom está fora da janela de validade.", null));
        }
        if (usageLimit != null && usageCount >= usageLimit) {
            notification.append(ErrorMessage.of(
                PromotionErrorCodes.COUPON_USAGE_LIMIT_REACHED, "O limite de uso do cupom foi atingido.", null));
        }
        if (minimumOrderTotal != null && !orderTotal.isGreaterThanOrEqualTo(minimumOrderTotal)) {
            notification.append(ErrorMessage.of(
                PromotionErrorCodes.COUPON_BELOW_MINIMUM_ORDER, "O total do pedido não atinge o mínimo do cupom.", null));
        }
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }

        final Money discountAmount = discount.computeOn(orderTotal);
        final Money finalTotal = orderTotal.subtract(discountAmount);
        this.usageCount++;
        this.updatedAt = Instant.now();
        return new AppliedDiscount(discountAmount, finalTotal);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new CouponValidator(this, handler).validate();
    }

    private static void throwIfInvalid(final Notification notification) {
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    /**
     * Descrição é opcional: em branco vira {@code null}; caso contrário, aparada.
     */
    private static String normalizeDescription(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public CouponCode getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public Discount getDiscount() {
        return discount;
    }

    public ValidityWindow getValidityWindow() {
        return validityWindow;
    }

    public Money getMinimumOrderTotal() {
        return minimumOrderTotal;
    }

    public Integer getUsageLimit() {
        return usageLimit;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public boolean isActive() {
        return active;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
