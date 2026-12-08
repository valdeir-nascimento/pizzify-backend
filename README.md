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

## 📚 Documentação

| Documento | Conteúdo |
| --- | --- |
| [docs/arquitetura.md](docs/arquitetura.md) | Clean Architecture, DDD/CQRS, camadas, blocos de construção, Facade/OHS + ACL, segurança |
| [docs/context-map.md](docs/context-map.md) | Mapa de contexto: os 13 bounded contexts e seus relacionamentos (ACL/OHS) |
| [docs/dominios.md](docs/dominios.md) | Detalhe de cada domínio: agregados, value objects e máquinas de estado |
| [docs/regras-de-negocio.md](docs/regras-de-negocio.md) | Invariantes e ciclos de vida por domínio |
| [docs/casos-de-uso.md](docs/casos-de-uso.md) | Catálogo de casos de uso (CQRS), mapa de endpoints e fluxo principal do pedido |
| [docs/diagramas.md](docs/diagramas.md) | Visões macro: C4 (contexto/contêineres), camadas, versionamento de banco |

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
