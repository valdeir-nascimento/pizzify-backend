# Regras de Negócio

Invariantes e máquinas de estado por domínio. Complementa [dominios.md](dominios.md) e
[casos-de-uso.md](casos-de-uso.md).

> Convenção de erros: o domínio lança `DomainException`; recusas de regra viram `Result` via Notification
> Pattern (ver [arquitetura.md](arquitetura.md#4-cqrs-na-camada-de-aplicação)).

---

## `customer` — Clientes & Endereços

- Cliente tem `status` **ACTIVE/INACTIVE**; desativação é **lógica** (não apaga).
- Endereço é **recurso próprio** (CRUD dedicado por cliente).
- Exatamente **um endereço default** por cliente; definir um novo default rebaixa o anterior.
- **CEP (feat. 003):** autopreenchimento consulta ViaCEP por ACL; falha do provedor não corrompe o cadastro.

---

## `product` — Catálogo

- Produto pertence a uma `Category`.
- **Disponibilidade** é alternável (ativar/desativar) sem apagar o produto.
- Categoria desativada → `ReactivateCategory` reverte.

---

## `order` — Ciclo de vida do pedido

O pedido é **imutável** após criado (itens com snapshot de preço/nome; endereço em snapshot). O caminho
de status depende do **tipo de entrega**:

```mermaid
stateDiagram-v2
    [*] --> RECEIVED : PlaceOrder
    RECEIVED --> PREPARING : advance (kitchen inicia)
    PREPARING --> OUT_FOR_DELIVERY : advance (DELIVERY)
    PREPARING --> READY_FOR_PICKUP : advance (PICKUP)
    OUT_FOR_DELIVERY --> DELIVERED : advance (delivery entrega)
    READY_FOR_PICKUP --> DELIVERED : advance (retirada)
    RECEIVED --> CANCELLED : cancel
    PREPARING --> CANCELLED : cancel
    DELIVERED --> [*]
    CANCELLED --> [*]
```

- **Terminais:** `DELIVERED` e `CANCELLED`.
- **Cancelamento** só a partir de `RECEIVED`/`PREPARING`.
- `order` é a **fonte da verdade do status**; quem avança são os contextos `kitchen` (pronto) e
  `delivery` (entregue) via `OrderProgressionFacade`.
- Cancelamento **não estorna** estoque (decisão da feat. 011).

---

## `kitchen` — Produção

```mermaid
stateDiagram-v2
    [*] --> QUEUED : OpenTicket
    QUEUED --> IN_PROGRESS : StartPreparation
    IN_PROGRESS --> READY : MarkReady → avança order
    QUEUED --> CANCELLED : cancel
    IN_PROGRESS --> CANCELLED : cancel
    READY --> [*]
    CANCELLED --> [*]
```

- Comanda nasce com **snapshot** dos itens do pedido.
- `MarkReady` sinaliza o `order` via ACL (avanço **same-tx best-effort** — FR-015).
- `kitchen` = verdade do **preparo**; `order` = verdade do **status**.

---

## `promotion` — Cupons

- Cupom tem código único; estado `ACTIVE` (desativação lógica).
- **Aplicação a pedido:** lê o total do `order` por ACL, calcula o desconto e **registra** uma
  `CouponApplication` — **não muta o pedido**.
- **Máx. 1 cupom por pedido**.
- Validade/limites do cupom são checados na aplicação.

---

## `delivery` — Entrega

```mermaid
stateDiagram-v2
    [*] --> AWAITING_DISPATCH : RegisterDelivery
    AWAITING_DISPATCH --> EN_ROUTE : Dispatch (atribui courier)
    EN_ROUTE --> DELIVERED : ConfirmDelivery → avança order
    EN_ROUTE --> FAILED : FailDelivery
    FAILED --> EN_ROUTE : (retentativa de despacho)
    DELIVERED --> [*]
```

- Entrega guarda **snapshot imutável** do endereço.
- `FAILED` é **não-terminal** (retentável); `DELIVERED` é terminal e **avança o order** via ACL.
- `delivery` = verdade da **logística**.

---

## `payment` — Pagamentos

```mermaid
stateDiagram-v2
    [*] --> PENDING : RegisterPayment
    PENDING --> PAID : ConfirmPayment
    PENDING --> FAILED : FailPayment
    FAILED --> PENDING : RetryPayment
    PAID --> REFUNDED : RefundPayment
    PENDING --> REFUNDED : RefundPayment
    FAILED --> REFUNDED : RefundPayment
    REFUNDED --> [*]
```

- **Ortogonal ao order:** pagar **não** muda o status do pedido.
- Valor = **LÍQUIDO** (total do `order` − desconto do `promotion`) via ACL.
- **1 pagamento por pedido**; formas: dinheiro / cartão / pix.
- `FAILED` é **não-terminal** (retentável); **`REFUNDED` é o único terminal**.
- Estorno permitido a qualquer momento.
- `Money` não floora no `subtract` → valor negativo é **recusado** (`payment.amount.invalid`).

---

## `inventory` — Estoque

- Movimentações: **entrada / saída / ajuste / perda**. Não se permite **saída manual** que deixe saldo negativo.
- **Alerta de estoque baixo** quando saldo ≤ limiar.
- **Ficha técnica** (`Recipe`): produto → insumos consumidos.
- **Baixa por pedido (`OrderConsumption`):** ACL lê itens do `order`, aplica a ficha e gera saídas.
  - **1 baixa por pedido** (idempotente).
  - Saldo insuficiente na baixa **reflete fato consumado** → permite saldo **negativo**/ruptura (decisão P3).
  - Produto **sem ficha** é ignorado na baixa.
  - Cancelamento de pedido **não estorna** a baixa.

---

## `notification` — Notificações

- Eventos: pedido **confirmado / em produção / saiu p/ entrega / entregue / cancelado**.
- Canais: **e-mail / SMS** (canal informado no comando; sem preferências persistidas).
- **Unicidade:** 1 aviso por `(pedido, evento, canal)` — duplicata **rejeitada**.
- `SENT` = terminal; `FAILED` = não-terminal (retentável). Falha de envio é **dado** (sem try/catch).
- Destinatário em **snapshot** no momento do disparo.

---

## `identity` — Autenticação & Autorização

- **Autorização coarse por papel** (`CUSTOMER` / `STAFF` / `ADMIN`) numa `SecurityFilterChain` transversal.
- **JWT stateless** (HS256); senhas **BCrypt**.
- Cliente **auto-registra** (`CUSTOMER`); `STAFF`/`ADMIN` **provisionados por admin**.
- **Bootstrap `ADMIN` idempotente** na subida.
- Conta tem `status` ACTIVE/INACTIVE (desativar/reativar).
