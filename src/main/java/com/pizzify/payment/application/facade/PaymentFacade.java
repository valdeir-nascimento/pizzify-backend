package com.pizzify.payment.application.facade;

/**
 * Porta pública do bounded context {@code payment} (010). Compõe (ISP) duas portas estreitas por
 * responsabilidade: {@link PaymentLifecycleFacade} (registrar/confirmar/falhar/retentar/estornar) e
 * {@link PaymentLookupFacade} (consultar por id, por pedido e listar) — espelhando a segregação do
 * {@code order} ({@code OrderFacade extends OrderProgressionFacade, OrderLookupFacade}).
 *
 * <p>O pagamento é a verdade da <b>liquidação financeira</b> e é <b>ortogonal</b> ao pedido — não
 * escreve/sinaliza o {@code order} (PAY-ORTH-001). "O pedido X está pago?" é respondido por
 * {@link PaymentLookupFacade#getByOrder}.
 */
public interface PaymentFacade extends PaymentLifecycleFacade, PaymentLookupFacade {
}
