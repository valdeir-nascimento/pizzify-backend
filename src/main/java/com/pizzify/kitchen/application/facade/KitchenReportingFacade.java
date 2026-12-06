package com.pizzify.kitchen.application.facade;

import com.pizzify.kitchen.application.common.KitchenProductionView;

import java.time.Instant;
import java.util.List;

/**
 * Porta pública publicada do {@code kitchen} para leitura da produção por período (Open Host Service),
 * oferecida ao contexto {@code reporting} (008). Contrato estreito e agnóstico de quem consome: devolve
 * as comandas abertas no intervalo {@code [from, to]} como projeções escalares (situação e marcos de
 * tempo), nunca as operações do ciclo de produção (ver {@link KitchenFacade}).
 */
public interface KitchenReportingFacade {

    List<KitchenProductionView> findProduction(Instant from, Instant to);
}
