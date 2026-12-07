package com.pizzify.order.application.facade;

import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.Result;

/**
 * Porta pública publicada do {@code order} para avançar o status de um pedido.
 *
 * <p>Contrato estreito (Open Host Service) oferecido a outros bounded contexts — por exemplo, o sinal
 * de "comanda pronta" vindo do {@code kitchen}. Descrito na linguagem do {@code order} e agnóstico de
 * quem consome: expõe só o avanço, nunca {@code place}/{@code list}/{@code cancel}, que são do próprio
 * order (ver {@link OrderFacade}).
 */
public interface OrderProgressionFacade {
    Result<OrderResponse> advance(AdvanceOrderStatusCommand command);
}
