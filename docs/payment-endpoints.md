# API de Pagamentos (`/api/v1/payments`) — feature 010-payments

Bounded context `payment`: liquidação financeira de um pedido. O pagamento calcula o **valor líquido**
na fronteira (total do pedido 005 − desconto de cupom 007, via ACL de entrada), copia um **snapshot
imutável** (valor + forma) e evolui por um ciclo de status. É **ortogonal** ao pedido: **não** altera o
status (fulfillment) do `order`. "O pedido X está pago?" é respondido por `GET /payments/by-order/{orderId}`.

Contrato completo (OpenAPI): [`specs/010-payments/contracts/payment-api.yaml`](../../specs/010-payments/contracts/payment-api.yaml).
Erros no formato `ProblemDetail` compartilhado (`shared.presentation`), iguais às features 001–009.

## Ciclo de status

```
register ─▶ PENDING
confirm:  PENDING ─▶ PAID       (carimba paidAt)
fail:     PENDING ─▶ FAILED     (carimba failedAt; grava failureReason)
retry:    FAILED  ─▶ PENDING    (limpa failureReason; reaproveita o mesmo registro)
refund:   PAID    ─▶ REFUNDED   (carimba refundedAt; grava refundReason)
```
Único terminal: `REFUNDED`. `FAILED` é não-terminal (retentáve). Transições fora da ordem ou em terminal →
`409 payment.transition.invalid`.

## Endpoints

| Método | Caminho | Descrição | Sucesso | Recusas |
|--------|---------|-----------|---------|---------|
| POST | `/api/v1/payments` | Registra o pagamento de um pedido (valor líquido via fronteira). Corpo `{ orderId, method }` (`method`: `CASH`/`CARD`/`PIX`). | `201` `PaymentResponse` (`PENDING`) | `422` `payment.order.not_found` / `payment.order.cancelled` (campo `orderId`); `400` forma fora do enum; `409` `payment.already_exists` |
| GET | `/api/v1/payments` | Lista pagamentos; filtros opcionais `status`, `method`, paginação `page`/`size`. | `200` página (`PageResult`) | — |
| GET | `/api/v1/payments/{id}` | Consulta por id. | `200` `PaymentResponse` | `404` `payment.not_found` |
| GET | `/api/v1/payments/by-order/{orderId}` | Consulta o pagamento de um pedido ("pago?") sem tocar o `order`. | `200` `PaymentResponse` | `404` `payment.not_found` |
| POST | `/api/v1/payments/{id}/confirm` | Confirma (`PENDING → PAID`). | `200` `PaymentResponse` (`PAID`) | `404` `payment.not_found`; `409` `payment.transition.invalid` |
| POST | `/api/v1/payments/{id}/fail` | Registra falha (`PENDING → FAILED`). Corpo `{ reason }`. | `200` `PaymentResponse` (`FAILED`) | `404`; `422` `payment.fail.reason_required`; `409` `payment.transition.invalid` |
| POST | `/api/v1/payments/{id}/retry` | Retenta (`FAILED → PENDING`). | `200` `PaymentResponse` (`PENDING`) | `404`; `409` `payment.transition.invalid` |
| POST | `/api/v1/payments/{id}/refund` | Estorna (`PAID → REFUNDED`), a qualquer momento. Corpo `{ reason }`. | `200` `PaymentResponse` (`REFUNDED`) | `404`; `422` `payment.refund.reason_required`; `409` `payment.transition.invalid` |

Concorrência em transições → `409 concurrent_modification` (lock otimista `@Version`, via
`GlobalExceptionHandler`).

## `PaymentResponse`

`id`, `orderId`, `amount` (líquido, snapshot), `method`, `status`, `failureReason` (ou `null`),
`refundReason` (ou `null`), `registeredAt`, `paidAt`/`failedAt`/`refundedAt` (ou `null`).
