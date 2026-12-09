package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.update.UpdateCouponCommand;
import com.pizzify.promotion.domain.enums.DiscountType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UpdateCouponRequest(
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    String description,

    @NotNull(message = "O tipo de desconto é obrigatório.")
    DiscountType discountType,

    @NotNull(message = "O valor do desconto é obrigatório.")
    @Positive(message = "O valor do desconto deve ser positivo.")
    BigDecimal discountValue,

    @NotNull(message = "A data de início da validade é obrigatória.")
    Instant validFrom,

    @NotNull(message = "A data de fim da validade é obrigatória.")
    Instant validUntil,

    @PositiveOrZero(message = "O valor mínimo do pedido não pode ser negativo.")
    BigDecimal minimumOrderTotal,

    @Positive(message = "O limite de uso deve ser positivo.")
    Integer usageLimit
) {

    public UpdateCouponCommand from(final UUID id) {
        return new UpdateCouponCommand(
            id,
            description,
            discountType,
            discountValue,
            validFrom,
            validUntil,
            minimumOrderTotal,
            usageLimit
        );
    }
}
