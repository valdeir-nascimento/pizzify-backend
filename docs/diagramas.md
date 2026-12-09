# Diagramas

Visões macro do sistema. Diagramas mais específicos vivem junto do seu assunto:

- **Mapa de contexto** → [context-map.md](context-map.md#2-diagrama-do-mapa-de-contexto)
- **Camadas (Clean Arch)** e **blocos de DDD/CQRS** → [arquitetura.md](arquitetura.md#2-visão-em-camadas-clean-architecture)
- **Diagramas de classe por domínio** → [dominios.md](dominios.md)
- **Máquinas de estado** (order, kitchen, delivery, payment) → [regras-de-negocio.md](regras-de-negocio.md)
- **Sequência da jornada do pedido** → [casos-de-uso.md](casos-de-uso.md#fluxo-principal-jornada-do-pedido)
- **Modelo de dados (ER)** → [seção 5 abaixo](#5-modelo-de-dados-er)

---

## 1. C4 — Contexto do sistema

```mermaid
flowchart TB
    cliente("👤 Cliente")
    staff("👤 Equipe / Admin")
    sistema["🍕 Pizzify Backend<br/><i>API REST de gestão de pizzaria</i>"]
    viacep[("ViaCEP<br/><i>CEP → endereço</i>")]
    canal[("E-mail / SMS<br/><i>provedor de envio</i>")]

    cliente -->|faz pedido, acompanha| sistema
    staff -->|cardápio, cozinha, entrega, relatórios| sistema
    sistema -->|consulta CEP| viacep
    sistema -->|notifica| canal

    classDef sys fill:#fecaca,stroke:#b91c1c,color:#111
    classDef ext fill:#f5f5f4,stroke:#78716c,color:#111
    class sistema sys
    class viacep,canal ext
```

---

## 2. C4 — Contêineres / módulos

Monólito modular: um deployable, 12 bounded contexts de negócio + `shared`, sobre um PostgreSQL.

```mermaid
flowchart TB
    subgraph app["Pizzify Backend (Spring Boot)"]
        sec["🔐 Camada de segurança (identity/013)<br/>SecurityFilterChain · JWT · papéis"]
        subgraph ctxs["Bounded contexts"]
          customer
          product
          order
          kitchen
          promotion
          delivery
          payment
          inventory
          notification
          reporting
        end
        shared["shared · DDD/CQRS/base REST"]
    end
    db[("PostgreSQL<br/>Flyway V1…V13")]

    sec --> ctxs
    ctxs --> shared
    ctxs --> db

    classDef sec fill:#ede9fe,stroke:#6d28d9,color:#111
    class sec sec
```

---

## 3. Camadas internas de um contexto

Padrão repetido em cada `com.pizzify.<contexto>` (regra de dependência para dentro):

```mermaid
flowchart TD
    P["presentation · REST"] --> A["application · use cases + Facade"]
    I["infrastructure · JPA + ACL"] --> A
    A --> D["domain · aggregates + VOs"]

    classDef inner fill:#fde68a,stroke:#b45309,color:#111
    class D inner
```

Detalhe completo, com a tabela de responsabilidades, em
[arquitetura.md](arquitetura.md#2-visão-em-camadas-clean-architecture).

---

## 4. Versionamento de banco (Flyway)

```mermaid
flowchart LR
    V1["V1-V3<br/>customer"] --> V4["V4<br/>product"] --> V5["V5,V7<br/>order"] --> V6["V6<br/>kitchen"] --> V8["V8<br/>promotion"] --> V9["V9<br/>delivery"] --> V10["V10<br/>payment"] --> V11["V11<br/>inventory"] --> V12["V12<br/>notification"] --> V13["V13<br/>identity"]
```

`reporting` (008) não tem migração: é somente leitura. Mapa completo em
[context-map.md](context-map.md#6-persistência-por-contexto).

---

## 5. Modelo de dados (ER)

Esquema físico do PostgreSQL (Flyway `V1`…`V13`). Cada bloco corresponde a um bounded context.

> **Leitura importante:** só existem **chaves estrangeiras _dentro_ de um mesmo contexto** (linhas sólidas
> abaixo). As referências **entre contextos** (`order_id`, `customer_id`, `product_id`) são **UUIDs opacos,
> sem FK** — validados por ACL no momento da escrita e, quando o dado precisa sobreviver a mudanças
> posteriores, copiados como **snapshot imutável** (contato/endereço no pedido, nome/preço nos itens etc.).
> Essas ligações lógicas estão na [seção 5.2](#52-referências-lógicas-entre-contextos-sem-fk).

### 5.1 Esquema físico (chaves estrangeiras reais)

```mermaid
erDiagram
    customer ||--o{ delivery_address : "customer_id"
    category ||--o{ product : "category_id"
    orders ||--|{ order_item : "order_id"
    kitchen_ticket ||--|{ kitchen_ticket_item : "ticket_id"
    coupon ||--o{ coupon_application : "coupon_id"
    courier |o--o{ delivery : "courier_id (anulável)"
    stock_item ||--o{ stock_movement : "stock_item_id"
    stock_item ||--o{ recipe_item : "stock_item_id"
    recipe ||--|{ recipe_item : "recipe_id"
    order_consumption ||--|{ order_consumption_item : "order_consumption_id"
    identity_account ||--|{ identity_account_role : "account_id"

    customer {
        uuid id PK
        varchar name
        varchar email
        varchar phone
        varchar status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    delivery_address {
        uuid id PK
        uuid customer_id FK
        varchar street
        varchar number
        varchar complement
        varchar district
        varchar city
        varchar state
        varchar zip_code
        bool is_default
    }
    category {
        uuid id PK
        varchar name
        varchar status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    product {
        uuid id PK
        uuid category_id FK
        varchar name
        varchar description
        numeric price
        varchar availability
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    orders {
        uuid id PK
        uuid customer_id
        varchar customer_name
        varchar customer_phone
        varchar delivery_type
        varchar status
        numeric total
        varchar addr_street
        varchar addr_number
        varchar addr_complement
        varchar addr_district
        varchar addr_city
        varchar addr_state
        varchar addr_zip_code
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    order_item {
        uuid id PK
        uuid order_id FK
        uuid product_id
        varchar product_name
        numeric unit_price
        int quantity
        numeric subtotal
    }
    kitchen_ticket {
        uuid id PK
        uuid order_id
        varchar status
        bigint version
        timestamptz opened_at
        timestamptz started_at
        timestamptz ready_at
        timestamptz cancelled_at
    }
    kitchen_ticket_item {
        uuid id PK
        uuid ticket_id FK
        uuid product_id
        varchar product_name
        int quantity
    }
    coupon {
        uuid id PK
        varchar code
        varchar description
        varchar discount_type
        numeric discount_value
        timestamptz valid_from
        timestamptz valid_until
        numeric minimum_order_total
        int usage_limit
        int usage_count
        bool active
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    coupon_application {
        uuid id PK
        uuid coupon_id FK
        uuid order_id
        numeric order_total
        numeric discount_amount
        numeric final_total
        timestamptz applied_at
    }
    courier {
        uuid id PK
        varchar name
        varchar phone
        bool active
        bigint version
    }
    delivery {
        uuid id PK
        uuid order_id
        uuid courier_id FK
        varchar status
        varchar failure_reason
        varchar street
        varchar number
        varchar complement
        varchar district
        varchar city
        varchar state
        varchar zip_code
        varchar customer_name
        varchar customer_phone
        bigint version
        timestamptz opened_at
        timestamptz dispatched_at
        timestamptz delivered_at
        timestamptz failed_at
    }
    payment {
        uuid id PK
        uuid order_id
        numeric amount
        varchar method
        varchar status
        varchar failure_reason
        varchar refund_reason
        bigint version
        timestamptz registered_at
        timestamptz paid_at
        timestamptz failed_at
        timestamptz refunded_at
    }
    stock_item {
        uuid id PK
        varchar name
        varchar unit_of_measure
        numeric current_quantity
        numeric minimum_quantity
        varchar status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    stock_movement {
        uuid id PK
        uuid stock_item_id FK
        varchar type
        numeric quantity
        varchar reason
        uuid order_id
        uuid product_id
        timestamptz occurred_at
    }
    recipe {
        uuid id PK
        uuid product_id
    }
    recipe_item {
        uuid id PK
        uuid recipe_id FK
        uuid stock_item_id FK
        numeric quantity_per_unit
    }
    order_consumption {
        uuid id PK
        uuid order_id
        timestamptz consumed_at
    }
    order_consumption_item {
        uuid id PK
        uuid order_consumption_id FK
        uuid product_id
        uuid stock_item_id
        numeric quantity
        bool ignored
    }
    notification {
        uuid id PK
        uuid order_id
        uuid customer_id
        varchar recipient_name
        varchar recipient_address
        varchar channel
        varchar event
        text content
        varchar status
        int attempt_count
        varchar last_failure_reason
        bigint version
        timestamptz created_at
        timestamptz updated_at
        timestamptz last_attempt_at
    }
    identity_account {
        uuid id PK
        varchar login_identifier
        varchar password_hash
        varchar status
        bigint version
        timestamptz created_at
        timestamptz updated_at
    }
    identity_account_role {
        uuid account_id PK, FK
        varchar role PK
    }
```

**Unicidades reforçadas no banco** (índices únicos): e-mail do cliente entre ativos · nome da categoria ·
(categoria, nome) do produto · 1 item por produto no pedido · 1 comanda por pedido · código do cupom ·
1 aplicação de cupom por pedido · 1 entrega por pedido · 1 pagamento por pedido · nome do insumo ·
1 ficha por produto · insumo único por ficha · 1 baixa por pedido · 1 aviso por (pedido, evento, canal) ·
login da conta. Saldo do insumo (`stock_item.current_quantity`) **pode ser negativo** (ruptura por baixa de
pedido) — sem `CHECK` de não-negatividade.

### 5.2 Referências lógicas entre contextos (sem FK)

O `order` é o hub: os contextos a jusante guardam `order_id` como UUID opaco; o pedido, por sua vez,
referencia `customer` e `product` (copiando snapshots). Nenhuma dessas setas é uma FK no banco.

```mermaid
flowchart LR
    order(("order<br/>(orders)"))
    customer["customer"]
    product["product"]
    kitchen["kitchen"]
    promotion["promotion"]
    delivery["delivery"]
    payment["payment"]
    inventory["inventory"]
    notification["notification"]

    order -. "customer_id + snapshot" .-> customer
    order -. "product_id + snapshot" .-> product
    kitchen -. "order_id" .-> order
    promotion -. "order_id" .-> order
    delivery -. "order_id" .-> order
    payment -. "order_id" .-> order
    inventory -. "order_id" .-> order
    notification -. "order_id + customer_id" .-> order
    inventory -. "product_id" .-> product

    classDef hub fill:#fecaca,stroke:#b91c1c,color:#111
    class order hub
```

`reporting` (008) não aparece: lê os dados dos demais contextos por portas de leitura, sem tabela própria.
