# Inventory (011) — Endpoints

Bounded context `inventory` (Estoque e Insumos). Contrato completo em
[contracts/inventory-api.yaml](../../specs/011-inventory/contracts/inventory-api.yaml). Autenticação fora de
escopo (como nas features anteriores). Erros em `application/problem+json` (ProblemDetail, `shared.presentation`): `NOT_FOUND`
(404) e `CONFLICT` (409) preservam o código específico; as demais recusas são `VALIDATION` (422) com o código
genérico `inventory.validation_failed` e os campos em `errors[].field`. Conflito de versão (lock otimista) →
409 `concurrent_modification`.

## Insumos — `/api/v1/stock-items`

| Método | Caminho | Descrição | Status |
|--------|---------|-----------|--------|
| POST | `/api/v1/stock-items` | Cadastra um insumo (nasce ativo, saldo 0) | 201 / 409 (`inventory.item.name.duplicate`) / 422 |
| GET | `/api/v1/stock-items?page&size&status&name` | Lista paginada (filtros opcionais) | 200 |
| GET | `/api/v1/stock-items/low-stock` | Insumos ativos abaixo do mínimo (com `missingToMinimum`/`rupture`) | 200 |
| GET | `/api/v1/stock-items/{id}` | Consulta por id | 200 / 404 |
| PUT | `/api/v1/stock-items/{id}` | Atualiza cadastro (nome/unidade/mínimo; unidade travada se há saldo) | 200 / 404 / 409 / 422 |
| POST | `/api/v1/stock-items/{id}/activate` | Ativa o insumo | 200 / 404 |
| POST | `/api/v1/stock-items/{id}/deactivate` | Inativa o insumo | 200 / 404 |
| POST | `/api/v1/stock-items/{id}/movements` | Registra movimentação `ENTRY`/`ISSUE`/`LOSS` (saída não deixa o saldo negativo) | 201 / 404 / 422 (`inventory.stock.insufficient`) / 409 |
| POST | `/api/v1/stock-items/{id}/adjust` | Ajuste de inventário (acerta o saldo) | 201 / 404 / 422 |
| GET | `/api/v1/stock-items/{id}/movements?page&size&type&from&to` | Histórico de movimentações (filtros opcionais) | 200 / 404 |

A quantidade atual **nunca** é editada pelo cadastro — só muda por movimentação. A saída manual (`ISSUE`/
`LOSS`) recusa saldo negativo; a baixa por pedido (abaixo) permite ruptura.

## Ficha técnica — `/api/v1/recipes`

| Método | Caminho | Descrição | Status |
|--------|---------|-----------|--------|
| PUT | `/api/v1/recipes/{productId}` | Define/redefine a ficha (1 por produto; substitui os itens) | 200 / 422 (`inventory.recipe.product.not_found`, `inventory.recipe.item.invalid`) |
| GET | `/api/v1/recipes/{productId}` | Consulta a ficha por produto | 200 / 404 (`inventory.recipe.not_found`) |

O produto é validado pela fronteira (ACL do catálogo 004); os insumos devem existir e estar ativos, sem
repetição, com `quantityPerUnit > 0`. Produto inexistente é tratado como dado inválido (422), não 404.

## Baixa por pedido — `/api/v1/order-consumptions`

| Método | Caminho | Descrição | Status |
|--------|---------|-----------|--------|
| POST | `/api/v1/order-consumptions` | Registra a baixa de insumos de um pedido | 201 / 404 (`inventory.order.not_found`) / 409 (`inventory.consumption.already_exists`) |
| GET | `/api/v1/order-consumptions/by-order/{orderId}` | Consulta a baixa de um pedido | 200 / 404 (`inventory.consumption.not_found`) |

Lê os itens do pedido pela fronteira (ACL do order 005) e aplica a ficha técnica de cada produto, gerando as
saídas (`issueForOrder`) e um snapshot (`lines`): linhas **consumidas** (`stockItemId` + `quantity`) e
**ignoradas** (`ignored = true`, produto sem ficha). A baixa reflete o fato consumado: **permite** saldo
negativo (ruptura) e **nunca** é recusada por saldo; garante 1 baixa por pedido. **Ortogonalidade**: o
`inventory` não altera o status do pedido — "pedido pago/produzido/entregue?" é de outros contextos; aqui só
se controla o estoque.
