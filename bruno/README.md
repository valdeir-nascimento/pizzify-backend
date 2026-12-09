# Pizzify API — Collection Bruno

Collection [Bruno](https://www.usebruno.com/) com **cenários de sucesso e de falha** para toda a API
(`/api/v1`). São 18 pastas (uma por grupo de endpoints) + `01-auth`, cobrindo o caminho feliz de cada
endpoint e as recusas típicas (validação, não encontrado, conflito, sem token, papel sem permissão).

## Como abrir

1. Instale o Bruno (app desktop ou `npm i -g @usebruno/cli`).
2. **Open Collection** → selecione a pasta `bruno/`.
3. Selecione o environment **Local** (canto superior direito). Ele aponta para
   `http://localhost:8080/api/v1`.
4. Suba o backend (ver [../README.md](../README.md#como-rodar)): `mvn spring-boot:run`.

Pela linha de comando: `bru run --env Local` (dentro de `bruno/`).

## Ordem de execução

As pastas são numeradas na ordem de dependência. **Rode `01-auth` primeiro**, depois as demais em ordem:
cada `(sucesso)` de criação guarda o id gerado numa variável de ambiente que as pastas seguintes
consomem (encadeamento).

| Variável | Preenchida por | Consumida por |
| --- | --- | --- |
| `adminToken` | `01-auth` → Login Admin | praticamente tudo |
| `customerToken` | `01-auth` → Login Cliente | cenários de **403** (papel CUSTOMER em rota de gestão) |
| `customerId` | `02-customers` → Criar cliente | `03-addresses`, `07-orders` |
| `addressId` | `03-addresses` → Adicionar endereço | `07-orders` (DELIVERY) |
| `categoryId` | `05-categories` → Criar categoria | `06-products` |
| `productId` | `06-products` → Criar produto | `07-orders`, `14-recipes` |
| `orderId` | `07-orders` → Criar pedido | `08-kitchen`, `09-coupons`, `11-deliveries`, `12-payments`, `15-order-consumptions`, `16-notifications` |
| `couponCode` / `couponId` | `09-coupons` → Criar cupom | aplicar cupom |
| `courierId` | `10-couriers` → Criar entregador | `11-deliveries` (dispatch) |
| `deliveryId` | `11-deliveries` → Criar entrega | transições da entrega |
| `paymentId` | `12-payments` → Registrar pagamento | transições do pagamento |
| `stockItemId` | `13-stock-items` → Criar insumo | `14-recipes` |
| `recipeId` / `accountId` / `notificationId` | respectivas pastas | leitura/transições internas |

Os cenários de **falha** são autocontidos (UUID zerado, corpos inválidos, token trocado), então não
dependem da ordem.

## Mapa de status (cenários de falha)

| Situação | HTTP |
| --- | --- |
| Validação / regra de negócio (JSON válido, dado inválido) | **422** |
| Corpo malformado/ausente ou enum fora do conjunto (Jackson) | **400** |
| Recurso não encontrado | **404** |
| Conflito / duplicado / transição de estado inválida | **409** |
| Sem token | **401** |
| Papel sem permissão | **403** |
| Fonte externa indisponível (ex.: ViaCEP) | **503** |

## Ressalvas de estado (a collection modifica dados reais)

Alguns `(sucesso)` só passam uma vez por banco, ou dependem do estado deixado pelo anterior — cada `.bru`
documenta isso no bloco `docs`. Os principais:

- **`01-auth` → Registrar cliente**: roda uma vez; repetir cai em 409 (coberto por "Registrar cliente duplicado").
- **`02-customers` → Desativar cliente** deixa `customerId` inativo; para rodar `03-addresses` em seguida,
  rode antes "Criar cliente (sucesso)" de novo (cliente inativo recusa endereço com 409).
- **`08-kitchen`**: `/ready` é terminal; `start → ready → cancel` não passam todos no mesmo ticket numa
  execução única.
- **`12-payments`**: `refund` leva a REFUNDED (terminal); o ciclo registrar → confirmar → estornar é
  linear.
- **`16-notifications` → Reenviar**: o provedor de envio é um **stub** que sempre marca `SENT` (terminal),
  então o reenvio de um aviso recém-criado retorna **409** — o cenário já assume isso.

## Autenticação

Todas as requisições (exceto as públicas `POST /auth/login` e `/auth/register`) usam Bearer:

```
auth:bearer {
  token: {{adminToken}}
}
```

O `adminToken` vem do admin bootstrap (`admin@pizzify.com` / `admin12345`). O `customerToken` vem do
cliente autorregistrado em `01-auth` e serve para provar os **403**.
