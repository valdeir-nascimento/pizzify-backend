package com.pizzify.order.application.facade;

import com.pizzify.order.application.common.OrderResponse;

import java.time.Instant;
import java.util.List;

/**
 * Porta pública publicada do {@code order} para leitura de vendas por período (Open Host Service),
 * oferecida ao contexto {@code reporting} (008). Contrato estreito e agnóstico de quem consome: devolve
 * os pedidos criados no intervalo {@code [from, to]} (todos os status — o consumidor decide o que
 * excluir), nunca {@code place}/{@code list}/{@code cancel} (ver {@link OrderFacade}).
 */
public interface OrderReportingFacade {

    List<OrderResponse> findSales(Instant from, Instant to);
}
