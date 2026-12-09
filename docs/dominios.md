# Domínios (Bounded Contexts)

Detalhe de cada bounded context: propósito, agregados, value objects e máquina de estados.
Para o relacionamento entre eles veja [context-map.md](context-map.md); para as regras veja
[regras-de-negocio.md](regras-de-negocio.md); para os casos de uso veja [casos-de-uso.md](casos-de-uso.md).

---

## 001 · `customer` — Clientes & Endereços

Perfil do cliente e seus **endereços de entrega** (tratados como recurso próprio, com endpoints
dedicados). O autopreenchimento por **CEP via ViaCEP** é a feature **003**, implementada como ACL em
`infrastructure/viacep` (não faz parte do CRUD de endereço).

- **Agregado:** `Customer` (contém a coleção de endereços).
- **Status:** `CustomerStatus` → `ACTIVE` / `INACTIVE` (desativação lógica).
- **Porta pública:** `CustomerFacade` (estende `CustomerLookupFacade`).

```mermaid
classDiagram
    class Customer {
      +CustomerId id
      +name
      +email
      +phone
      +CustomerStatus status
      +addresses
    }
    class Address {
      +AddressId id
      +cep
      +street
      +number
      +city
      +boolean default
    }
    Customer "1" o-- "*" Address
```

---

## 004 · `product` — Catálogo / Cardápio

O cardápio. Bounded context independente do `customer`. CRUD de produto + categoria e controle de
disponibilidade (ativar/desativar).

- **Agregados:** `Product`, `Category`.
- **Status:** `CategoryStatus` → `ACTIVE`; produto tem disponibilidade própria.
- **Portas:** `ProductFacade`, `CategoryFacade`, `ProductLookupFacade` (consumida por `order` e `inventory`).

```mermaid
classDiagram
    class Category {
      +CategoryId id
      +name
      +CategoryStatus status
    }
    class Product {
      +ProductId id
      +name
      +Money price
      +boolean available
    }
    Product --> Category : pertence a
```

---

## 005 · `order` — Pedidos

Hub do domínio. O pedido referencia `customer` e `product` **por id**, mas guarda **snapshots**
imutáveis (preço do item, endereço) no momento da criação. É a **fonte da verdade do status**.

- **Agregado:** `Order` (raiz) + itens.
- **Status:** `OrderStatus` (ver [máquina de estados](regras-de-negocio.md#order--ciclo-de-vida-do-pedido)).
- **Portas segregadas (OHS):** `OrderLookupFacade`, `OrderProgressionFacade`, `OrderReportingFacade`,
  e `OrderFacade` que estende todas.

```mermaid
classDiagram
    class Order {
      +OrderId id
      +CustomerId customerId
      +OrderStatus status
      +AddressSnapshot deliveryAddress
      +Money total
      +items
    }
    class OrderItem {
      +ProductId productId
      +String nameSnapshot
      +Money priceSnapshot
      +int quantity
    }
    Order "1" *-- "*" OrderItem
```

---

## 006 · `kitchen` — Produção na Cozinha

A **comanda** (ticket) com snapshot dos itens. Representa a verdade do *preparo*. Quando a comanda fica
pronta, sinaliza o `order` via ACL para avançar o status.

- **Agregado:** `KitchenTicket`.
- **Status:** `ProductionStatus` → `QUEUED → IN_PROGRESS → READY` / `CANCELLED`.
- **Portas:** `KitchenFacade`, `KitchenProductionFacade`, `KitchenLookupFacade`, `KitchenReportingFacade`.

---

## 007 · `promotion` — Cupons & Descontos

CRUD de cupom + **aplicação** a um pedido. O ACL lê o total do `order`, calcula e **registra** o desconto,
sem mutar o pedido. Um cupom por pedido.

- **Agregados:** `Coupon`, `CouponApplication` (registro da aplicação a um pedido).
- **Estado:** `CouponState` → `ACTIVE` (desativação lógica).
- **Portas:** `PromotionFacade`, `PromotionLookupFacade` (consumida por `payment`),
  `PromotionReportingFacade`.

---

## 008 · `reporting` — Relatórios & Analytics

Contexto **somente leitura**, **sem tabela própria**. Lê as fontes por porta de leitura por período (OHS).
Quatro relatórios: **vendas**, **top produtos**, **uso de cupons** e **produção da cozinha**.

- **Agregados:** nenhum (read model montado on-the-fly).
- **Faturamento:** todos os pedidos **exceto cancelados**; líquido = total do `order` − descontos do `promotion`.
- **Porta:** `ReportingFacade`.

---

## 009 · `delivery` — Entrega / Logística

Despacha a entrega da comanda pronta ao endereço do cliente, com **snapshot imutável** do endereço,
entregador e ciclo de status. Ao entregar, sinaliza o `order` via ACL. Fecha o fim do ciclo do pedido.

- **Agregados:** `Delivery`, `Courier` (entregador).
- **Status:** `DeliveryStatus` → `AWAITING_DISPATCH → EN_ROUTE → DELIVERED` / `FAILED`.
- **Portas:** `DeliveryFacade`, `CourierFacade`.

```mermaid
classDiagram
    class Delivery {
      +DeliveryId id
      +OrderId orderId
      +CourierId courierId
      +AddressSnapshot address
      +DeliveryStatus status
    }
    class Courier {
      +CourierId id
      +name
      +active
    }
    Delivery --> Courier : atribuída a
```

---

## 010 · `payment` — Pagamentos

Registra/liquida o pagamento do pedido. **Ortogonal** ao `order` (não muda o status). Valor **LÍQUIDO**
(total do `order` − cupom do `promotion`) via ACL. Formas: dinheiro, cartão, pix. Estorno a qualquer
momento. Um pagamento por pedido.

- **Agregado:** `Payment`.
- **Status:** `PaymentStatus` → `PENDING → PAID` / `FAILED` (retentável) / `REFUNDED` (único terminal).
- **Portas:** `PaymentFacade`, `PaymentLifecycleFacade`, `PaymentLookupFacade`.
- **Detalhe:** o `Money` do payment **não** faz floor no `subtract` (expõe `isNegative`) para manter
  alcançável a recusa `payment.amount.invalid`.

---

## 011 · `inventory` — Estoque / Insumos

CRUD de insumo + **movimentações** (entrada/saída/ajuste/perda), **alerta de estoque baixo**,
**ficha técnica** (produto → insumos) e **baixa automática por pedido** (ACL lê itens do `order`,
aplica a ficha, gera saídas; uma baixa por pedido).

- **Agregados:** `StockItem`, `StockMovement`, `Recipe` (ficha), `OrderConsumption` (baixa por pedido).
- **Status:** `StockItemStatus` → `ACTIVE`.
- **VO:** `Quantity` (espelha o `Money` do payment).
- **Portas:** `StockItemRegistrationFacade`, `StockItemLifecycleFacade`, `StockItemQueryFacade`,
  `StockMovementFacade`, `RecipeFacade`, `OrderConsumptionFacade`.

```mermaid
classDiagram
    class StockItem {
      +StockItemId id
      +name
      +Quantity balance
      +Quantity lowStockThreshold
      +StockItemStatus status
    }
    class StockMovement {
      +type: IN/OUT/ADJUST/LOSS
      +Quantity amount
    }
    class Recipe {
      +ProductId productId
      +ingredients
    }
    class OrderConsumption {
      +OrderId orderId
    }
    StockItem "1" o-- "*" StockMovement
    Recipe --> StockItem : consome
    OrderConsumption --> Recipe : aplica
```

---

## 012 · `notification` — Notificações

Consumidor-folha. Avisa o cliente sobre eventos do pedido (confirmado, em produção, saiu p/ entrega,
entregue, cancelado) por **e-mail/SMS**. Disparo por comando sob demanda: lê `order` + `customer` por ACL,
monta a mensagem, registra e envia por porta de saída (stub `LoggingNotificationSenderAdapter`).

- **Agregado:** `Notification` (destinatário em snapshot).
- **Status:** `NotificationStatus` → `PENDING → SENT` (terminal) / `FAILED` (retentável).
- **Regra de unicidade:** uma notificação por `(pedido, evento, canal)`; duplicata rejeitada.
- **Porta:** `NotificationFacade`.

---

## 013 · `identity` — Autenticação & Autorização

Credenciais e acesso, **independente do `customer`** e **sem ACL**. Autorização **coarse por papel** numa
camada de segurança transversal — os contextos 001–012 não são alterados.

- **Agregado:** `Account`.
- **Status:** `AccountStatus` → `ACTIVE` / `INACTIVE`.
- **Papéis:** `CUSTOMER` (auto-registro), `STAFF` / `ADMIN` (provisionados por admin; bootstrap `ADMIN`).
- **Porta:** `IdentityFacade`. Detalhe de endpoints em [auth-endpoints.md](auth-endpoints.md).

---

## `shared` — Núcleo comum

Não é domínio de negócio. Fornece os blocos reutilizados por todos:
`AggregateRoot`/`Entity`/`ValueObject`/`Identifier`, `Validator`/`ValidationHandler`/`Notification`
(domínio); `Command`/`Query`/`CommandUseCase`/`QueryUseCase`/`Result`/`PageResult` (aplicação);
`GlobalExceptionHandler`/`ProblemDetails`/`ResponseFactory` (apresentação). Ver
[arquitetura.md](arquitetura.md#3-blocos-de-construção-do-domínio-shareddomain).
