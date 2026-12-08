package com.pizzify.kitchen.application.facade;

/**
 * Porta pública do contexto {@code kitchen}. Compõe as portas estreitas por papel (ISP/OHS):
 *
 * <ul>
 *   <li>{@link KitchenProductionFacade} — comandos do ciclo de produção (abrir/iniciar/pronta/cancelar);</li>
 *   <li>{@link KitchenLookupFacade} — consultas de comandas (por id, por pedido, fila);</li>
 *   <li>{@link KitchenReportingFacade} — leitura da produção por período, publicada ao {@code reporting} (008).</li>
 * </ul>
 *
 * <p>Consumidores devem depender da porta mais estreita que lhes basta; esta união existe para o uso
 * em contexto (ex.: o {@code KitchenController}).
 */
public interface KitchenFacade extends KitchenProductionFacade, KitchenLookupFacade, KitchenReportingFacade {
}
