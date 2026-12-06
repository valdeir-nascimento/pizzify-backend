package com.pizzify.kitchen.domain.gateway;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.view.KitchenProductionRow;

import java.time.Instant;
import java.util.List;

public interface KitchenTicketQueryGateway {
    List<KitchenTicket> findQueue(ProductionStatus status, int page, int size);

    long count(ProductionStatus status);

    /**
     * Comandas abertas no intervalo {@code [from, to]} (inclusivo), como projeções escalares (sem os
     * itens), para o relatório de produção da cozinha (008), ordenadas por {@code openedAt}.
     */
    List<KitchenProductionRow> findOpenedBetween(Instant from, Instant to);
}
