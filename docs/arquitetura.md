# Arquitetura

O **Pizzify Backend** é um monólito modular em **Java 21 + Spring Boot 3.3.5**, organizado por
**Bounded Contexts** (DDD estratégico) e, dentro de cada contexto, por **Clean Architecture** com
**CQRS** aplicado na camada de aplicação.

> Para o mapa de relacionamento entre contextos, veja [context-map.md](context-map.md).
> Para o detalhe de cada domínio, veja [dominios.md](dominios.md).

---

## 1. Stack tecnológica

| Camada | Tecnologia |
| --- | --- |
| Linguagem | Java 21 (usa `record`, `sealed`, `List.getFirst()`, pattern matching) |
| Framework | Spring Boot 3.3.5 (Web, Validation, Data JPA) |
| Persistência | PostgreSQL + Hibernate/JPA |
| Migrações | Flyway (`V1`…`V13`) |
| Segurança | Spring Security + OAuth2 Resource Server (JWT HMAC HS256, BCrypt) |
| Boilerplate | Lombok (camadas application/infrastructure/presentation; domínio é Lombok-free) |
| Testes | JUnit 5, Mockito, MockMvc, ArchUnit; ITs com Postgres externo |

---

## 2. Visão em camadas (Clean Architecture)

Cada bounded context (`com.pizzify.<contexto>`) repete as quatro camadas. A **regra de dependência**
aponta sempre para dentro: nada no domínio conhece Spring, JPA ou HTTP.

```mermaid
flowchart TD
    subgraph CTX["com.pizzify.&lt;contexto&gt;"]
        P["presentation<br/>Controllers REST · DTOs · mapeadores"]
        A["application<br/>Use cases (CQRS) · Facades · Ports"]
        D["domain<br/>Aggregates · Value Objects · Domain Services · Enums"]
        I["infrastructure<br/>Adapters JPA · ACL · beans Spring"]
    end

    P --> A
    I --> A
    A --> D
    P -. nunca .-> D
    I -. implementa ports de .-> A

    classDef inner fill:#fde68a,stroke:#b45309,color:#111
    classDef outer fill:#e0e7ff,stroke:#4338ca,color:#111
    class D inner
    class P,A,I outer
```

| Camada | Responsabilidade | Depende de |
| --- | --- | --- |
| `domain` | Regras de negócio puras: agregados, VOs, serviços de domínio, invariantes | nada (só `shared.domain`) |
| `application` | Orquestra casos de uso (Command/Query), define **ports** (interfaces), expõe **Facades** | `domain` |
| `infrastructure` | Implementa ports: adapters JPA, **ACL** cross-context, configuração de beans | `application`, `domain` |
| `presentation` | Controllers REST, DTOs de request/response, tradução HTTP ↔ aplicação | `application` |

As fronteiras são **verificadas por ArchUnit** (`ArchitectureTest` em cada contexto) —
ver [context-map.md](context-map.md#5-fronteiras-verificadas-por-archunit).

---

## 3. Blocos de construção do domínio (`shared.domain`)

Base comum de DDD tática reutilizada por todos os contextos:

```mermaid
classDiagram
    class Identifier~T~ {
      +getValue() T
    }
    class ValueObject
    class Entity~ID~
    class AggregateRoot~ID~
    class Validator {
      +validate()
    }
    class ValidationHandler
    class Notification

    AggregateRoot --|> Entity
    Entity --> Identifier : id
    AggregateRoot ..> Validator : autovalida via
    Validator ..> ValidationHandler : acumula erros
    Notification ..|> ValidationHandler
```

- **`AggregateRoot` / `Entity` / `ValueObject`** — estereótipos tácticos de DDD.
- **`Identifier<UUID>`** — identidade tipada (`.getValue()` devolve o `UUID`); nunca se passa `UUID` cru.
- **Autovalidação por `Validator` separado** — o agregado delega a checagem de invariantes a um
  `Validator` próprio que acumula erros num `ValidationHandler` (`Notification`), em vez de
  espalhar `if`s pelo construtor. Regras que envolvem mais de um agregado ficam em **serviços de domínio**.
- **`DomainException` / `NotificationException`** — o domínio sinaliza violação lançando exceção
  (sem stacktrace, por performance).

Convenção registrada em: *Blocos de domínio DDD*, *Testes usam Test Data Builder*.

---

## 4. CQRS na camada de aplicação

Todo caso de uso implementa um de dois contratos (`shared.application`):

```mermaid
flowchart LR
    subgraph Write
      Cmd["Command"] --> CUC["CommandUseCase&lt;IN,OUT&gt;"]
    end
    subgraph Read
      Qry["Query"] --> QUC["QueryUseCase&lt;IN,OUT&gt;"]
    end
    CUC --> R["Result&lt;OUT&gt;"]
    QUC --> R
```

- **Port única por caso de uso** — uma interface `...UseCase` (estende `CommandUseCase` ou
  `QueryUseCase`); a implementação é um `...ApplicationService`.
- **Entrada tipada** — `Command` (escrita) ou `Query` (leitura); o DTO de request HTTP traduz via `from()`.
- **Notification Pattern + `Result`** — o caso de uso **não usa `try/catch`**. O domínio lança
  `DomainException`; o fluxo de regra de negócio recusada vira `Result<OUT>` (erro vs. sucesso) por meio de
  objetos de recusa. Convenção em: *Padrão use case / erro*.
- **Paginação** — leituras de lista devolvem `PageResult`/`PageResponse` com `PageMetadata`.

### Convenção de pacotes (context-first)

```
com.pizzify.<contexto>.application.<feature>     // create, update, get, list, deactivate…
com.pizzify.<contexto>.application.common        // compartilhado do contexto
com.pizzify.<contexto>.application.facade        // porta pública (<Contexto>Facade)
```

Features são curtas, no singular e em inglês (`create`, `update`, `retrieve/get`, `retrieve/list`,
`deactivate`, `address/*`). O catálogo completo está em [casos-de-uso.md](casos-de-uso.md).

---

## 5. Comunicação entre contextos — Facade (OHS) + ACL

```mermaid
flowchart LR
    subgraph Consumidor["Contexto consumidor"]
      UC["Use case"] --> PORT["Port de saída<br/>(interface na application)"]
      ACL["infrastructure/acl<br/>Adapter"] -. implementa .-> PORT
    end
    subgraph Fornecedor["Contexto fornecedor"]
      FAC["&lt;Contexto&gt;Facade<br/>(application/facade)"]
    end
    ACL --> FAC

    classDef port fill:#dcfce7,stroke:#15803d,color:#111
    class FAC,PORT port
```

- **Facade = porta pública (OHS - Open Host Service).** Único ponto de entrada de um contexto a partir
  de fora. É **segregada em interfaces estreitas por papel** (ex.: `order` expõe
  `OrderProgressionFacade` + `OrderLookupFacade`, e `OrderFacade` estende ambas). Nome agnóstico de consumidor.
- **ACL (Anti-Corruption Layer).** Somente `com.pizzify.<ctx>.infrastructure.acl` pode cruzar a fronteira,
  e só pode tocar a camada `application` alheia (a Facade). O ACL traduz o modelo externo para o modelo
  interno do consumidor, protegendo o domínio de mudanças no fornecedor.
- Regra guardada por **ArchUnit** (archunit-junit5). Detalhe em [context-map.md](context-map.md).

Convenções: *Fronteiras de contexto + ArchUnit*, *Segregação do Facade (OHS)*.

---

## 6. Persistência

- **Load-then-apply-or-create** — os adapters JPA fazem *load* antes do `save()` e deixam o JPA decidir
  *insert* vs. *update*; o domínio **não** carrega flag `isNew` (convenção *Sem flag isNew na persistência*).
- **`@Version`** vive apenas na entity JPA (optimistic locking), nunca no agregado de domínio.
- **Migrações Flyway** versionadas `V1`…`V13`, uma faixa por contexto (ver
  [context-map.md](context-map.md#6-persistência-por-contexto)).

---

## 7. Segurança (transversal)

Introduzida pela feature **013-auth-access** (contexto `identity`) sem alterar os contextos 001–012:

- **Autorização coarse por papel** aplicada numa única `SecurityFilterChain` (só rotas-string, para
  manter o ArchUnit limpo). Papéis: `CUSTOMER`, `STAFF`, `ADMIN`.
- **JWT stateless** (HMAC HS256) via OAuth2 Resource Server; senhas com **BCrypt**.
- Cliente se **auto-registra**; equipe/admin são **provisionados por admin** (bootstrap `ADMIN` idempotente).
- Endpoints em [auth-endpoints.md](auth-endpoints.md).

---

## 8. Camada REST (presentation)

- Base comum em `shared.presentation`: `GlobalExceptionHandler`, `ProblemDetails`, `ResponseFactory`.
- **Bean Validation na borda**: as classes `Request` são anotadas (`@NotBlank`, `@NotNull`, `@Email`, `@Size`,
  `@Positive`, `@Valid` para cascata etc.) e os controllers usam `@Valid @RequestBody`. Uma falha vira
  `MethodArgumentNotValidException`, tratada pelo `GlobalExceptionHandler` com o **mesmo formato do domínio**:
  `422` `application/problem+json`, `type` `/problems/<contexto>/validation-failed` (contexto derivado do pacote
  da classe validada) e a extensão `errors` (`{field, message}` por campo). Fica como defesa de borda; a validação
  de negócio no domínio permanece como rede de segurança para chamadas não-HTTP.
- Corpo malformado ou tipo/enum inválido (Jackson) → `400`; recusas de regra → código próprio (`ErrorCode`) → 404/409/422.
- Bases de rota: `/api/v1/...` (ver [casos-de-uso.md](casos-de-uso.md#mapa-de-endpoints)).
