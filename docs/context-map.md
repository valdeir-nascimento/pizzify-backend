# Mapa de Contexto

O Pizzify é dividido em **13 bounded contexts** (12 de negócio + `shared`). Cada um é independente e
só se comunica com os demais pela porta pública (**Facade / OHS**) através de um **ACL** no lado
consumidor — nunca por acesso direto a domínio ou banco alheio.

> Fundamentos do padrão em [arquitetura.md](arquitetura.md#5-comunicação-entre-contextos--facade-ohs--acl).

---

## 1. Contextos

| # | Contexto | Papel | Agregado(s) raiz |
| --- | --- | --- | --- |
| 001 | `customer` | Cadastro do cliente + endereços de entrega | `Customer` |
| 003 | `customer` (ACL ViaCEP) | Autopreenchimento de endereço por CEP | — (ACL p/ ViaCEP) |
| 004 | `product` | Catálogo / cardápio (produtos + categorias) | `Product`, `Category` |
| 005 | `order` | Pedidos: itens com snapshot, ciclo de status | `Order` |
| 006 | `kitchen` | Produção na cozinha (comanda) | `KitchenTicket` |
| 007 | `promotion` | Cupons e descontos | `Coupon`, `CouponApplication` |
| 008 | `reporting` | Relatórios/analytics (somente leitura) | — (lê fontes por porta) |
| 009 | `delivery` | Entrega/logística + entregadores | `Delivery`, `Courier` |
| 010 | `payment` | Pagamentos | `Payment` |
| 011 | `inventory` | Estoque/insumos, ficha técnica, baixa por pedido | `StockItem`, `StockMovement`, `Recipe`, `OrderConsumption` |
| 012 | `notification` | Notificações ao cliente | `Notification` |
| 013 | `identity` | Credenciais/acesso (autenticação e autorização) | `Account` |
| — | `shared` | Blocos de DDD, CQRS, base REST | — |

---

## 2. Diagrama do mapa de contexto

Legenda: **OHS** = Open Host Service (Facade pública) · **ACL** = Anti-Corruption Layer (consumidor)
· a seta aponta **do consumidor para o fornecedor** (`consumidor --ACL--> fornecedor`).

```mermaid
flowchart TB
    customer["customer 001<br/><i>perfil + endereços</i>"]
    product["product 004<br/><i>cardápio</i>"]
    order["order 005<br/><i>pedido / status</i>"]
    kitchen["kitchen 006<br/><i>produção</i>"]
    promotion["promotion 007<br/><i>cupons</i>"]
    delivery["delivery 009<br/><i>logística</i>"]
    payment["payment 010<br/><i>pagamento</i>"]
    inventory["inventory 011<br/><i>estoque</i>"]
    notification["notification 012<br/><i>avisos</i>"]
    reporting["reporting 008<br/><i>relatórios (R/O)</i>"]
    viacep(("ViaCEP<br/><i>externo</i>"))

    %% order compõe a partir de customer + product
    order -->|ACL lookup| customer
    order -->|ACL lookup| product

    %% customer usa ViaCEP para CEP (feature 003)
    customer -->|ACL| viacep

    %% kitchen e delivery leem e avançam o order
    kitchen -->|ACL lookup + advance| order
    delivery -->|ACL lookup + advance| order

    %% promotion lê total do pedido
    promotion -->|ACL lookup| order

    %% payment: valor líquido = order - cupom
    payment -->|ACL lookup| order
    payment -->|ACL lookup| promotion

    %% inventory: baixa por itens do pedido + existência de produto
    inventory -->|ACL lookup itens| order
    inventory -->|ACL existência| product

    %% notification lê pedido + cliente
    notification -->|ACL lookup| order
    notification -->|ACL lookup| customer

    %% reporting lê várias fontes (somente leitura)
    reporting -->|ACL R/O| order
    reporting -->|ACL R/O| promotion
    reporting -->|ACL R/O| kitchen

    classDef core fill:#fecaca,stroke:#b91c1c,color:#111
    classDef supp fill:#e0e7ff,stroke:#4338ca,color:#111
    classDef ro fill:#dcfce7,stroke:#15803d,color:#111
    classDef ext fill:#f5f5f4,stroke:#78716c,color:#111
    class order core
    class customer,product,kitchen,promotion,delivery,payment,inventory,notification supp
    class reporting ro
    class viacep ext
```

> **`identity` (013) não aparece** no mapa de ACL: ele é **transversal** (camada de segurança por
> papel) e **sem ACL** — não lê nem é lido pelos demais contextos.

---

## 3. Relacionamentos (quem consome quem)

| Consumidor | Fornecedor | Facade consumida | ACL adapter | O que faz |
| --- | --- | --- | --- | --- |
| `order` | `customer` | `CustomerLookupFacade` | `CustomerLookupAdapter` | valida cliente + snapshot do endereço |
| `order` | `product` | `ProductLookupFacade` | `ProductLookupAdapter` | valida item + snapshot de preço |
| `customer` | ViaCEP (ext.) | — | `infrastructure/viacep` | autopreenche endereço por CEP (feat. 003) |
| `kitchen` | `order` | `OrderLookup/ProgressionFacade` | `OrderLookupAdapter`, `OrderProgressionAdapter` | abre comanda; sinaliza "pronta" → avança order |
| `delivery` | `order` | `OrderLookup/ProgressionFacade` | `OrderLookupAdapter`, `OrderProgressionAdapter` | despacha; ao entregar avança order |
| `promotion` | `order` | `OrderLookupFacade` | `OrderLookupAdapter` | lê total do pedido p/ calcular desconto |
| `payment` | `order` | `OrderLookupFacade` | `OrderLookupAdapter` | lê total do pedido |
| `payment` | `promotion` | `PromotionLookupFacade` | `CouponDiscountAdapter` | lê desconto → valor **líquido** |
| `inventory` | `order` | `OrderLookupFacade` | `OrderItemsLookupAdapter` | lê itens do pedido p/ baixa de estoque |
| `inventory` | `product` | `ProductLookupFacade` | `ProductExistenceAdapter` | valida existência do produto na ficha |
| `notification` | `order` | `OrderLookupFacade` | `OrderLookupAdapter` | dados do pedido/evento |
| `notification` | `customer` | `CustomerLookupFacade` | `CustomerLookupAdapter` | destinatário (snapshot) |
| `reporting` | `order` | `OrderReportingFacade` | `OrderSalesAclAdapter` | vendas por período |
| `reporting` | `promotion` | `PromotionReportingFacade` | `CouponUsageAclAdapter` | uso de cupons |
| `reporting` | `kitchen` | `KitchenReportingFacade` | `KitchenProductionAclAdapter` | produção da cozinha |

### Regra de "verdade" do status do pedido

`order` é a **fonte da verdade do status**. `kitchen` é a verdade do *preparo* e `delivery` a verdade da
*logística*; quando a comanda fica pronta ou a entrega é concluída, esses contextos **avançam o order
via ACL** (`OrderProgressionFacade`). `payment` é **ortogonal**: registra pagamento mas **não** muda o
status do pedido ("pedido pago?" é pergunta ao contexto `payment`).

---

## 4. Direção de dependência (padrões DDD)

```mermaid
flowchart LR
    U["Upstream (fornecedor / OHS)"] -->|publica contrato| D["Downstream (consumidor / ACL)"]
    note["O downstream se protege do upstream com ACL.<br/>order é o hub: upstream de kitchen/delivery/promotion/payment/inventory/notification/reporting"]
```

- **`order`** é o *hub* do domínio (upstream da maioria).
- **`reporting`** é puramente **downstream** e **somente leitura** (não tem tabela própria).
- **`notification`** e **`inventory`** são **consumidores-folha** (não são upstream de ninguém — não têm porta de saída de negócio além da própria Facade administrativa).
- **`identity`** é **isolado** (transversal, sem ACL).

---

## 5. Fronteiras verificadas por ArchUnit

Cada contexto tem um `ArchitectureTest` (archunit-junit5 1.5.0) que garante:

1. **Regra de dependência** das camadas (domain não depende de application/infra/presentation).
2. A fronteira entre contextos só é cruzada por `com.pizzify.<ctx>.infrastructure.acl`.
3. O ACL só toca a **camada application** (Facade) do contexto alheio — nunca `domain` nem `infrastructure`.

---

## 6. Persistência por contexto

| Migração | Contexto | Conteúdo |
| --- | --- | --- |
| `V1`, `V2`, `V3` | `customer` | tabelas de cliente, `@Version`, endereço default |
| `V4` | `product` | catálogo (produtos + categorias) |
| `V5`, `V7` | `order` | pedidos + índices de listagem |
| `V6` | `kitchen` | comandas |
| `V8` | `promotion` | cupons |
| `V9` | `delivery` | entregas + entregadores |
| `V10` | `payment` | pagamentos |
| `V11` | `inventory` | 6 tabelas (insumo, movimentação, ficha, consumo…) |
| `V12` | `notification` | notificações |
| `V13` | `identity` | contas de acesso |

> `reporting` (008) **não tem tabela própria** — lê as fontes por porta de leitura por período.
