package com.pizzify.payment.domain.service;

import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.gateway.CouponDiscountGateway;
import com.pizzify.payment.domain.gateway.OrderLookupGateway;
import com.pizzify.payment.domain.gateway.view.OrderView;
import com.pizzify.payment.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, no registro do pagamento, o valor devido na fronteira (PAY-AMOUNT-001): o pedido deve existir
 * e não estar cancelado (sobre a porta ACL {@link OrderLookupGateway}); o valor líquido é
 * {@code total − desconto}, com o desconto lido do cupom aplicado ({@link CouponDiscountGateway}, 0 sem
 * cupom). Espelha como o Relatórios (008) compõe o faturamento líquido, sem o domínio conhecer
 * {@code order}/{@code promotion}.
 */
public class ChargeResolutionService {

    private static final String CANCELLED = "CANCELLED";

    private final OrderLookupGateway orderLookup;
    private final CouponDiscountGateway couponDiscount;

    public ChargeResolutionService(final OrderLookupGateway orderLookup, final CouponDiscountGateway couponDiscount) {
        this.orderLookup = orderLookup;
        this.couponDiscount = couponDiscount;
    }

    /**
     * @throws DomainException quando o pedido não existe ({@code payment.order.not_found}), está cancelado
     *                         ({@code payment.order.cancelled}) ou o líquido é negativo
     *                         ({@code payment.amount.invalid}, defensivo).
     */
    public ResolvedCharge resolve(final UUID orderId) {
        final OrderView order = orderLookup.find(orderId)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId")));
        if (CANCELLED.equals(order.status())) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_ORDER_CANCELLED, "Pedido está cancelado.", "orderId"));
        }
        final Money discount = couponDiscount.discountFor(orderId).orElse(Money.ZERO);
        final Money amount = order.total().subtract(discount);
        if (amount.isNegative()) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_AMOUNT_INVALID, "O valor líquido do pedido é inválido.", "amount"));
        }
        return new ResolvedCharge(amount);
    }
}
