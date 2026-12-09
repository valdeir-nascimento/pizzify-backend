# Pizzify Backend

API REST de gestão de pizzaria — monólito modular em **Java 21 + Spring Boot 3.3.5**, organizado por
**Bounded Contexts** (DDD) com **Clean Architecture** e **CQRS** em cada contexto.

## Como rodar

```bash
# compilar e testar
mvn clean test

# subir a aplicação
mvn spring-boot:run
```

Testes de integração usam **Postgres externo** (não Testcontainers no Windows): subir o container
`pizzify-it-pg` (porta `55432`, user/db `pizzify`) e rodar
`mvn clean verify -Dit.db.url=...`.

## Stack

| | |
| --- | --- |
| Linguagem / Framework | Java 21 · Spring Boot 3.3.5 (Web, Validation, Data JPA) |
| Banco / Migrações | PostgreSQL · Flyway (`V1`…`V13`) |
| Segurança | Spring Security · OAuth2 Resource Server (JWT HS256) · BCrypt |
| Testes | JUnit 5 · Mockito · MockMvc · ArchUnit |

---

## 🗄️ Modelo de dados (ER)

Esquema físico do PostgreSQL (Flyway `V1`…`V13`). **Só há chave estrangeira _dentro_ de um mesmo bounded
context** (linhas sólidas). As referências _entre_ contextos (`order_id`, `customer_id`, `product_id`) são
**UUIDs opacos, sem FK** — validados por ACL na escrita e preservados como _snapshot_ imutável quando
precisam sobreviver a mudanças posteriores. O mapa dessas ligações lógicas está em
[docs/diagramas.md §5.2](docs/diagramas.md#52-referências-lógicas-entre-contextos-sem-fk).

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
    }
    delivery_address {
        uuid id PK
        uuid customer_id FK
        varchar street
        varchar number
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
    }
    product {
        uuid id PK
        uuid category_id FK
        varchar name
        numeric price
        varchar availability
        bigint version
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
        varchar addr_zip_code
        bigint version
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
        timestamptz opened_at
        bigint version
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
        varchar discount_type
        numeric discount_value
        timestamptz valid_from
        timestamptz valid_until
        int usage_count
        bool active
        bigint version
    }
    coupon_application {
        uuid id PK
        uuid coupon_id FK
        uuid order_id
        numeric order_total
        numeric discount_amount
        numeric final_total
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
        varchar street
        varchar zip_code
        varchar customer_name
        varchar customer_phone
        bigint version
    }
    payment {
        uuid id PK
        uuid order_id
        numeric amount
        varchar method
        varchar status
        bigint version
    }
    stock_item {
        uuid id PK
        varchar name
        varchar unit_of_measure
        numeric current_quantity
        numeric minimum_quantity
        varchar status
        bigint version
    }
    stock_movement {
        uuid id PK
        uuid stock_item_id FK
        varchar type
        numeric quantity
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
        varchar recipient_address
        varchar channel
        varchar event
        varchar status
        int attempt_count
        bigint version
    }
    identity_account {
        uuid id PK
        varchar login_identifier
        varchar password_hash
        varchar status
        bigint version
    }
    identity_account_role {
        uuid account_id PK, FK
        varchar role PK
    }
```

> Diagrama completo (todas as colunas) e o mapa de referências lógicas entre contextos:
> [docs/diagramas.md §5](docs/diagramas.md#5-modelo-de-dados-er).

---

## 📚 Documentação

| Documento | Conteúdo |
| --- | --- |
| [docs/arquitetura.md](docs/arquitetura.md) | Clean Architecture, DDD/CQRS, camadas, blocos de construção, Facade/OHS + ACL, segurança |
| [docs/context-map.md](docs/context-map.md) | Mapa de contexto: os 13 bounded contexts e seus relacionamentos (ACL/OHS) |
| [docs/dominios.md](docs/dominios.md) | Detalhe de cada domínio: agregados, value objects e máquinas de estado |
| [docs/regras-de-negocio.md](docs/regras-de-negocio.md) | Invariantes e ciclos de vida por domínio |
| [docs/casos-de-uso.md](docs/casos-de-uso.md) | Catálogo de casos de uso (CQRS), mapa de endpoints e fluxo principal do pedido |
| [docs/diagramas.md](docs/diagramas.md) | Visões macro: C4 (contexto/contêineres), camadas, versionamento de banco e **modelo de dados (ER)** |

### Referência de endpoints

| | |
| --- | --- |
| [docs/auth-endpoints.md](docs/auth-endpoints.md) | Autenticação e contas (`/api/v1/auth`, `/api/v1/accounts`) |
| [docs/payment-endpoints.md](docs/payment-endpoints.md) | Pagamentos (`/api/v1/payments`) |
| [docs/inventory-endpoints.md](docs/inventory-endpoints.md) | Estoque (`/api/v1/stock-items`, `/api/v1/recipes`, `/api/v1/order-consumptions`) |
| [docs/notification-endpoints.md](docs/notification-endpoints.md) | Notificações (`/api/v1/notifications`) |

---

## Bounded contexts (resumo)

| # | Contexto | Papel |
| --- | --- | --- |
| 001/003 | `customer` | clientes + endereços (CEP via ViaCEP) |
| 004 | `product` | catálogo / cardápio |
| 005 | `order` | pedidos (hub, fonte da verdade do status) |
| 006 | `kitchen` | produção na cozinha |
| 007 | `promotion` | cupons e descontos |
| 008 | `reporting` | relatórios (somente leitura) |
| 009 | `delivery` | entrega / logística |
| 010 | `payment` | pagamentos |
| 011 | `inventory` | estoque / insumos |
| 012 | `notification` | notificações ao cliente |
| 013 | `identity` | autenticação e autorização (transversal) |

> Os diagramas usam **Mermaid** e são renderizados direto no GitHub e na maioria dos editores Markdown.
