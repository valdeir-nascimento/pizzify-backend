package com.pizzify.payment.domain.service;

import com.pizzify.payment.domain.valueobject.Money;

/**
 * Resultado da resolução do valor devido na fronteira: o valor líquido (total do pedido − desconto de
 * cupom) a gravar como snapshot no registro do pagamento.
 */
public record ResolvedCharge(Money amount) {
}
