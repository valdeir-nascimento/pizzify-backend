package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.create.CreateCouponCommand;
import com.pizzify.promotion.domain.enums.DiscountType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponRequest(
    @NotBlank(message = "O código do cupom é obrigatório.")
    @Size(max = 50, message = "O código do cupom deve ter no máximo 50 caracteres.")
    String code,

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

    public CreateCouponCommand from() {
        return new CreateCouponCommand(
            code,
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
