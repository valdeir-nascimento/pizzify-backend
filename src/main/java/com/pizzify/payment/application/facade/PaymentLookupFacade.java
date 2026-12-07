package com.pizzify.payment.application.facade;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdQuery;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderQuery;
import com.pizzify.payment.application.retrieve.list.ListPaymentsQuery;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta estreita de <b>consulta</b> de pagamentos (lado de leitura/CQRS): por id, pelo id do pedido
 * ("o pedido X está pago?", sem tocar o {@code order}) e listagem paginada com filtros. Segregada do ciclo
 * de vida ({@link PaymentLifecycleFacade}) por responsabilidade (ISP).
 */
public interface PaymentLookupFacade {

    Result<PaymentResponse> getById(GetPaymentByIdQuery query);

    Result<PaymentResponse> getByOrder(GetPaymentByOrderQuery query);

    Result<PageResult<PaymentResponse>> list(ListPaymentsQuery query);
}
