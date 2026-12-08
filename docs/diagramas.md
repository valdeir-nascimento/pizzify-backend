# Diagramas

Visões macro do sistema. Diagramas mais específicos vivem junto do seu assunto:

- **Mapa de contexto** → [context-map.md](context-map.md#2-diagrama-do-mapa-de-contexto)
- **Camadas (Clean Arch)** e **blocos de DDD/CQRS** → [arquitetura.md](arquitetura.md#2-visão-em-camadas-clean-architecture)
- **Diagramas de classe por domínio** → [dominios.md](dominios.md)
- **Máquinas de estado** (order, kitchen, delivery, payment) → [regras-de-negocio.md](regras-de-negocio.md)
- **Sequência da jornada do pedido** → [casos-de-uso.md](casos-de-uso.md#fluxo-principal-jornada-do-pedido)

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
