package com.pizzify.order.application.facade;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.shared.application.Result;

/**
 * Porta pública publicada do {@code order} para consultar um pedido por id.
 *
 * <p>Contrato estreito (Open Host Service) oferecido a outros bounded contexts — por exemplo, o
 * {@code kitchen} lendo o pedido para montar a comanda. Descrito na linguagem do {@code order} e
 * agnóstico de quem consome: expõe só a consulta por id, nunca {@code place}/{@code list}/{@code cancel},
 * que são do próprio order (ver {@link OrderFacade}).
 */
public interface OrderLookupFacade {
    Result<OrderResponse> getById(GetOrderByIdQuery query);
}
