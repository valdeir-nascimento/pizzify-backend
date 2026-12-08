# Casos de Uso

Catálogo dos casos de uso por contexto. Cada caso de uso é uma **port** (`...UseCase`, estende
`CommandUseCase` ou `QueryUseCase`) implementada por um `...ApplicationService`
(ver [arquitetura.md](arquitetura.md#4-cqrs-na-camada-de-aplicação)). **C** = Command (escrita),
**Q** = Query (leitura).

---

## 001 · `customer`

| Caso de uso | Tipo | Descrição |
| --- | --- | --- |
| `CreateCustomer` | C | cadastra cliente |
| `UpdateCustomer` | C | atualiza dados |
| `DeactivateCustomer` | C | desativação lógica |
| `GetCustomerById` | Q | busca por id |
| `ListCustomers` | Q | listagem paginada |
| `AddAddress` | C | adiciona endereço |
| `UpdateAddress` | C | atualiza endereço |
| `RemoveAddress` | C | remove endereço |
| `SetDefaultAddress` | C | define default |
| `GetAddress` / `ListAddresses` | Q | consulta endereços |
| `LookupAddressByCep` | Q | autopreenche via ViaCEP (feat. 003) |

## 004 · `product`

| Caso de uso | Tipo |
| --- | --- |
| `CreateProduct` / `UpdateProduct` / `DeactivateProduct` / `ReactivateProduct` | C |
| `GetProductById` / `ListProducts` | Q |
| `CreateCategory` / `UpdateCategory` / `DeactivateCategory` / `ReactivateCategory` | C |
| `GetCategoryById` / `ListCategories` | Q |

## 005 · `order`

| Caso de uso | Tipo | Descrição |
| --- | --- | --- |
| `PlaceOrder` | C | cria pedido (snapshots de cliente/produto) |
| `AdvanceOrderStatus` | C | avança status (usado por kitchen/delivery) |
| `CancelOrder` | C | cancela (só RECEIVED/PREPARING) |
| `GetOrderById` / `ListOrders` | Q | consulta |

## 006 · `kitchen`

| Caso de uso | Tipo |
| --- | --- |
| `OpenKitchenTicket` / `StartPreparation` / `MarkTicketReady` / `CancelKitchenTicket` | C |
| `GetKitchenTicketById` / `GetKitchenTicketByOrder` / `ListProductionQueue` | Q |

## 007 · `promotion`

| Caso de uso | Tipo |
| --- | --- |
| `CreateCoupon` / `UpdateCoupon` / `DeactivateCoupon` | C |
| `ApplyCoupon` | C |
| `GetCouponById` / `GetCouponByCode` / `ListCoupons` | Q |

## 008 · `reporting`

| Caso de uso | Tipo | Relatório |
| --- | --- | --- |
| `GetSalesReport` | Q | vendas por período |
| `GetTopProducts` | Q | produtos mais vendidos |
| `GetCouponUsageReport` | Q | uso de cupons |
| `GetKitchenProductionReport` | Q | produção da cozinha |

## 009 · `delivery`

| Caso de uso | Tipo |
| --- | --- |
| `RegisterDelivery` / `DispatchDelivery` / `ConfirmDelivery` / `FailDelivery` | C |
| `GetDeliveryById` / `GetDeliveryByOrder` / `ListDeliveries` | Q |
| `RegisterCourier` / `DeactivateCourier` | C |
| `GetCourierById` / `ListCouriers` | Q |

## 010 · `payment`

| Caso de uso | Tipo |
| --- | --- |
| `RegisterPayment` / `ConfirmPayment` / `FailPayment` / `RetryPayment` / `RefundPayment` | C |
| `GetPaymentById` / `GetPaymentByOrder` / `ListPayments` | Q |

## 011 · `inventory`

| Caso de uso | Tipo |
| --- | --- |
| `CreateStockItem` / `UpdateStockItem` / `ActivateStockItem` / `DeactivateStockItem` | C |
| `AdjustStock` / `RegisterStockMovement` | C |
| `GetStockItemById` / `ListStockItems` / `ListLowStock` / `ListMovements` | Q |
| `DefineRecipe` | C |
| `GetRecipeByProduct` | Q |
| `RegisterOrderConsumption` | C |
| `GetConsumptionByOrder` | Q |

## 012 · `notification`

| Caso de uso | Tipo |
| --- | --- |
| `SendNotification` / `RetryNotification` | C |
| `GetNotificationById` / `ListNotifications` / `ListNotificationsByOrder` | Q |

## 013 · `identity`

| Caso de uso | Tipo |
| --- | --- |
| `RegisterCustomerAccount` | C | auto-registro do cliente |
| `ProvisionAccount` | C | admin provisiona STAFF/ADMIN |
| `Authenticate` | C | login → JWT |
| `DeactivateAccount` / `ReactivateAccount` | C |
| `GetAccountById` / `ListAccounts` | Q |

---

## Mapa de endpoints

Bases de rota REST (`/api/v1`):

| Base | Contexto |
| --- | --- |
| `/api/v1/customers`, `/api/v1/customers/{customerId}/addresses`, `/api/v1/cep` | customer |
| `/api/v1/products`, `/api/v1/categories` | product |
| `/api/v1/orders` | order |
| `/api/v1/kitchen/tickets` | kitchen |
| `/api/v1/coupons` | promotion |
| `/api/v1/reports` | reporting |
| `/api/v1/deliveries`, `/api/v1/couriers` | delivery |
| `/api/v1/payments` | payment |
| `/api/v1/stock-items`, `/api/v1/recipes`, `/api/v1/order-consumptions` | inventory |
| `/api/v1/notifications` | notification |
| `/api/v1/auth`, `/api/v1/accounts` | identity |

Detalhes de payload: [auth-endpoints.md](auth-endpoints.md) · [payment-endpoints.md](payment-endpoints.md)
· [inventory-endpoints.md](inventory-endpoints.md) · [notification-endpoints.md](notification-endpoints.md).

---

## Fluxo principal (jornada do pedido)

Diagrama de sequência da jornada ponta a ponta, mostrando os casos de uso e os saltos cross-context (ACL):

```mermaid
sequenceDiagram
    actor Cliente
    participant O as order
    participant C as customer
    participant P as product
    participant Pr as promotion
    participant Pay as payment
    participant K as kitchen
    participant Inv as inventory
    participant D as delivery
    participant N as notification

    Cliente->>O: PlaceOrder
    O->>C: ACL lookup cliente + endereço
    O->>P: ACL lookup produto + preço
    O-->>Cliente: pedido RECEIVED

    Cliente->>Pr: ApplyCoupon
    Pr->>O: ACL lê total → registra desconto

    Cliente->>Pay: RegisterPayment / ConfirmPayment
    Pay->>O: ACL lê total
    Pay->>Pr: ACL lê desconto → valor líquido

    K->>O: OpenTicket (lê pedido)
    K->>K: Start → MarkReady
    K->>O: ACL advance → PREPARING/pronto
    K->>Inv: (gatilho) RegisterOrderConsumption
    Inv->>O: ACL lê itens → baixa estoque

    D->>O: RegisterDelivery (lê endereço)
    D->>D: Dispatch → ConfirmDelivery
    D->>O: ACL advance → DELIVERED

    N->>O: SendNotification (lê pedido)
    N->>C: ACL lê destinatário
    N-->>Cliente: e-mail/SMS do evento
```
