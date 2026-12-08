# Notificações — Endpoints (feature 012)

Bounded context `notification` (012): avisa o cliente sobre eventos do ciclo de vida do pedido
(confirmado / em produção / saiu para entrega / entregue / cancelado) por e-mail ou SMS. É um
**consumidor-folha ortogonal**: lê `order` (005) e `customer` (001) por ACL de entrada, **não** altera
nenhum outro contexto. O envio ao provedor externo é uma porta de saída (stub de logging nesta fase).

Contrato de referência: [contracts/notification-api.yaml](../../specs/012-notifications/contracts/notification-api.yaml).

Base: `/api/v1/notifications`.

## Enviar um aviso

`POST /api/v1/notifications`

```json
{ "orderId": "<uuid>", "event": "ORDER_CONFIRMED", "channel": "EMAIL" }
```

- `event`: `ORDER_CONFIRMED` | `ORDER_IN_PRODUCTION` | `ORDER_OUT_FOR_DELIVERY` | `ORDER_DELIVERED` | `ORDER_CANCELLED`
- `channel`: `EMAIL` | `SMS`

Resolve o destinatário na fronteira (pedido → cliente), monta o conteúdo, cria o aviso, tenta entregar e
registra o resultado.

| Situação | Status | Código |
| --- | --- | --- |
| Criado e entregue | `201` | corpo com `status: SENT`, `attemptCount: 1` |
| Falha de envio (dado, não erro) | `201` | corpo com `status: FAILED`, `lastFailureReason` |
| Pedido inexistente | `404` | `notification.order.not_found` |
| Cliente inexistente | `404` | `notification.customer.not_found` |
| Sem contato do canal (e-mail p/ EMAIL, telefone p/ SMS) | `422` | `notification.customer.contact.missing` |
| Canal/evento fora do enum | `400` | corpo não lido (Jackson) |
| Combinação `(pedido, evento, canal)` repetida | `409` | `notification.duplicate` |

> **Falha de envio como dado (NOT-SEND-001)**: a indisponibilidade do provedor **não** é erro HTTP — o
> aviso é persistido `FAILED` (retentável) e a operação retorna `201`.

## Retentar um aviso que falhou

`POST /api/v1/notifications/{id}/retry`

Reaproveita o mesmo registro (destinatário/canal/conteúdo em snapshot). `SENT` é terminal.

| Situação | Status | Código |
| --- | --- | --- |
| Reentregue | `200` | `status: SENT` (ou `FAILED` em nova falha), tentativas incrementadas |
| Aviso inexistente | `404` | `notification.not_found` |
| Aviso já `SENT` | `409` | `notification.already_sent` |

## Consultar um aviso

`GET /api/v1/notifications/{id}` → `200` com o aviso, ou `404` `notification.not_found`.

## Listar avisos

`GET /api/v1/notifications`

- `?orderId=<uuid>` → **histórico do pedido** (array, mais recentes primeiro); vazio se nenhum.
- sem `orderId` → **página** filtrável de auditoria.

Parâmetros de filtro/paginação (sem `orderId`): `status`, `channel`, `event`,
`from`/`to` (ISO-8601 date-time), `page` (default `0`), `size` (default `20`, teto `100`).
Resposta paginada: `{ content, page, size, totalElements, totalPages }`.
