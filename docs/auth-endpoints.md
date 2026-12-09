# API de Autenticação e Contas (`/api/v1/auth`, `/api/v1/accounts`) — feature 013-auth-access

Bounded context `identity`: credenciais e acesso (independente do `customer`, que é o perfil do cliente).
A autorização é **coarse por papel**, aplicada numa **camada de segurança transversal** (uma única
`SecurityFilterChain`): os contextos de negócio 001–012 **não** têm código alterado — a proteção é por
rota/método, com as rotas tratadas apenas como strings (sem acoplamento entre contextos).

A credencial de sessão é um **JWT HMAC HS256 autocontido** (claims `sub`=id da conta, `loginId`, `roles`,
`iat`/`exp`), validado em cada requisição pelo resource server **sem** consultar o banco (stateless). A senha
é guardada **apenas como hash** (BCrypt) e **nunca** trafega em respostas.

Contrato completo (OpenAPI): [`specs/013-auth-access/contracts/identity-api.yaml`](../../specs/013-auth-access/contracts/identity-api.yaml).
Matriz rota→papel: [`specs/013-auth-access/contracts/authorization-matrix.md`](../../specs/013-auth-access/contracts/authorization-matrix.md).
Erros no formato `ProblemDetail` compartilhado (`shared.presentation`), iguais às features 001–012.

## Papéis

`CUSTOMER`, `ATTENDANT`, `KITCHEN`, `DELIVERY`, `MANAGER`, `ADMIN`. A autoridade no Spring Security é
`ROLE_<NOME>`. `ADMIN` tem acesso pleno (está implícito em toda regra). Cliente **se auto-registra** (só
`CUSTOMER`, sem elevação); equipe/admin são **provisionados por um ADMIN**. Um ADMIN inicial é semeado no
start (bootstrap, idempotente).

## Endpoints de identidade

| Método | Caminho | Acesso | Descrição | Sucesso | Recusas |
|--------|---------|--------|-----------|---------|---------|
| POST | `/api/v1/auth/register` | **público** | Auto-registro de cliente. Corpo `{ loginIdentifier, password }`. Nasce `CUSTOMER`/`ACTIVE`. | `201` `AccountResponse` | `409` `identity.loginIdentifier.duplicate`; `422` `identity.loginIdentifier.invalid`/`identity.password.weak`/`identity.password.required` |
| POST | `/api/v1/auth/login` | **público** | Autentica e emite a credencial de sessão. Corpo `{ loginIdentifier, password }`. | `200` `AuthenticationResponse` | `401` `identity.credentials.invalid` (genérico: inexistente, senha errada **ou** conta inativa — não revela qual) |
| POST | `/api/v1/accounts` | **ADMIN** | Provisiona conta de equipe/admin. Corpo `{ loginIdentifier, password, roles[] }`. | `201` `AccountResponse` | `409` `identity.loginIdentifier.duplicate`; `422` `identity.role.required`/`identity.role.invalid`/senha/login |
| GET | `/api/v1/accounts` | **ADMIN** | Lista contas; filtros opcionais `role`, `status`, paginação `page`/`size`. | `200` página (`PageResult`) | — |
| GET | `/api/v1/accounts/{id}` | **ADMIN** | Consulta por id (sem senha). | `200` `AccountResponse` | `404` `identity.account.notFound` |
| POST | `/api/v1/accounts/{id}/deactivate` | **ADMIN** | Desativa (`ACTIVE → INACTIVE`). Conta inativa não autentica. | `200` `AccountResponse` (`INACTIVE`) | `404`; `422` `identity.account.status.invalidTransition` |
| POST | `/api/v1/accounts/{id}/reactivate` | **ADMIN** | Reativa (`INACTIVE → ACTIVE`). | `200` `AccountResponse` (`ACTIVE`) | `404`; `422` `identity.account.status.invalidTransition` |

Sem credencial em endpoint protegido → `401 authentication_required`. Papel insuficiente → `403 access_denied`.
Token adulterado/expirado → `401`. (Respostas 401/403 saem pelos handlers da própria cadeia de segurança —
`RestAuthenticationEntryPoint`/`RestAccessDeniedHandler` —, não pelo `GlobalExceptionHandler`.)

## Autorização dos contextos de negócio (resumo)

Regras aplicadas por rota (detalhe e ordem na matriz; escrita antes de leitura; `ADMIN` em todas):

| Domínio | Rota(s) | Papéis (+ ADMIN) |
|---------|---------|------------------|
| Clientes/Endereços (001/002) | `/api/v1/customers/**` | CUSTOMER, ATTENDANT, MANAGER |
| CEP (003) | `GET /api/v1/cep/**` | CUSTOMER, ATTENDANT, MANAGER |
| Catálogo (004) | `GET /api/v1/products/**`, `/api/v1/categories/**` | qualquer autenticado |
| Catálogo (004) – escrita | `POST/PUT/DELETE` nas mesmas | MANAGER |
| Pedidos (005) | `/api/v1/orders`, `/api/v1/orders/{id}` | CUSTOMER, ATTENDANT, MANAGER |
| Pedidos (005) – transições | `POST /api/v1/orders/*/advance|cancel` | ATTENDANT, MANAGER |
| Cozinha (006) | `GET /api/v1/kitchen/tickets/**` | KITCHEN, ATTENDANT, MANAGER |
| Cozinha (006) – escrita | `POST /api/v1/kitchen/tickets/**` | KITCHEN, MANAGER |
| Cupons (007) – aplicar | `POST /api/v1/coupons/apply` | CUSTOMER, ATTENDANT, MANAGER |
| Cupons (007) – gestão | `/api/v1/coupons/**` | MANAGER |
| Relatórios (008) | `/api/v1/reports/**` | MANAGER |
| Entrega (009) | `/api/v1/couriers/**` | MANAGER |
| Entrega (009) | `/api/v1/deliveries/**` | DELIVERY, MANAGER |
| Pagamentos (010) | `/api/v1/payments/**` | ATTENDANT, MANAGER |
| Estoque (011) – consulta | `GET /api/v1/stock-items/**`, `/api/v1/recipes/**` | KITCHEN, MANAGER |
| Estoque (011) – escrita / baixa | demais `/api/v1/stock-items/**`, `/api/v1/recipes/**`, `/api/v1/order-consumptions/**` | MANAGER |
| Notificações (012) | `/api/v1/notifications/**` | ATTENDANT, MANAGER |
| _fallback_ | `anyRequest()` | qualquer autenticado |

## `AccountResponse` / `AuthenticationResponse`

- **`AccountResponse`**: `id`, `loginIdentifier`, `roles[]`, `status` (`ACTIVE`/`INACTIVE`), `createdAt`,
  `updatedAt`. **Nunca** inclui senha ou hash.
- **`AuthenticationResponse`**: `accessToken` (JWT), `tokenType` (`Bearer`), `expiresAt`, `roles[]`.

## Configuração (produção)

Os defaults do `application.yml` são **apenas de desenvolvimento**. Em produção, defina por variável de
ambiente (nunca comitadas):

- `PIZZIFY_JWT_SECRET` → `pizzify.security.jwt.secret` — segredo HMAC, **≥ 32 bytes** (obrigatório sobrescrever).
- `pizzify.security.jwt.ttl` — validade do token (default `PT1H`).
- `PIZZIFY_BOOTSTRAP_ADMIN_LOGIN` / `PIZZIFY_BOOTSTRAP_ADMIN_PASSWORD` → `pizzify.identity.bootstrap.admin.login`/`...password`
  — credenciais do ADMIN inicial (sobrescrever e, de preferência, desativar/rotacionar após o primeiro acesso).

Fora de escopo nesta feature: recuperação de senha por e-mail, OAuth externo/social e 2FA.
