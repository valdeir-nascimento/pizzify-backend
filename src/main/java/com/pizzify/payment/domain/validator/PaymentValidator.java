package com.pizzify.payment.domain.validator;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

/**
 * Regras de campo do agregado {@link Payment} no registro: {@code orderId} presente; {@code amount}
 * presente e {@code ≥ 0}; {@code method} presente. A existência/estado do pedido, a composição do valor
 * líquido e a unicidade do pagamento são resolvidas pelos serviços de domínio, antes de montar o agregado.
 */
public class PaymentValidator extends Validator {

    private final Payment payment;

    public PaymentValidator(final Payment payment, final ValidationHandler handler) {
        super(handler);
        this.payment = payment;
    }

    @Override
    public void validate() {
        addErrorIf(
            payment.getOrderId() == null,
            PaymentErrorCodes.PAYMENT_ORDER_NOT_FOUND,
            "O pedido do pagamento é obrigatório.",
            "orderId"
        );
        if (payment.getAmount() == null) {
            addError(PaymentErrorCodes.PAYMENT_AMOUNT_REQUIRED, "O valor do pagamento é obrigatório.", "amount");
        } else {
            addErrorIf(
                payment.getAmount().isNegative(),
                PaymentErrorCodes.PAYMENT_AMOUNT_INVALID,
                "O valor do pagamento não pode ser negativo.",
                "amount"
            );
        }
        addErrorIf(
            payment.getMethod() == null,
            PaymentErrorCodes.PAYMENT_METHOD_REQUIRED,
            "A forma de pagamento é obrigatória.",
            "method"
        );
    }
}
