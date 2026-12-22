# Contrato: API Gateway

## Objetivo

Definir o comportamento da borda HTTP entre clientes, API Gateway e backend
Condommus App Core. O Gateway deve proteger e encaminhar requisições sem substituir as
regras de autenticação, autorização ou negócio do backend.

## Endpoint base

```text
https://api.<ambiente>.condomus.com
```

Rotas de negócio devem utilizar o prefixo `/v1`.

## Rotas

| Método | Rota | Autenticação |
|---|---|---|
| `POST` | `/v1/auth/token` | Pública, com credenciais |
| `POST` | `/v1/auth/refresh` | Pública, com refresh token |
| `POST` | `/v1/tenants` | Bootstrap local; admin em produção |
| `GET` | `/v1/tenants` | Bearer token |
| `GET` | `/v1/residents` | Bearer token |
| `POST` | `/v1/residents` | Bearer token |
| `GET` | `/v1/packages` | Bearer token |
| `POST` | `/v1/packages` | Bearer token |
| `POST` | `/v1/visitor-invitations` | Bearer token |
| `POST` | `/v1/visitor-invitations/revoke` | Bearer token |
| `POST` | `/v1/visitor-invitations/validate` | Bearer ou fluxo público controlado |
| `GET` | `/v1/visitor-invitations/public` | Token público do convite |
| `POST` | `/v1/visitor-invitations/authorize` | Bearer token |
| `GET` | `/v1/visitor-invitations/pending-authorizations` | Bearer token |
| `GET` | `/v1/gatehouse/alerts` | Bearer de `CONCIERGE`, `PORTEIRO` ou `ADMIN` |
| `POST` | `/v1/gatehouse/alerts/attend` | Bearer de `CONCIERGE`, `PORTEIRO` ou `ADMIN` |

O Gateway não deve expor endpoints internos de repositories, migrations ou
Secrets Manager.

## Headers obrigatórios

Requisições de negócio devem aceitar:

```http
Authorization: Bearer <accessToken>
correlationId: <uuid>
flowId: <string>
channelId: <web|mobile|portal|integration>
Content-Type: application/json
Accept: application/json
```

O Gateway deve gerar `correlationId` quando ausente, preservá-lo durante o
request e devolvê-lo na resposta.

## Autenticação na borda

- O Gateway pode rejeitar tokens estruturalmente inválidos ou expirados.
- O backend continua responsável por validar assinatura, contexto,
  `accountStatus`, `tenantId`, scopes e permissões.
- A aplicação não deve confiar somente em headers adicionados pelo cliente.
- Claims encaminhadas para o backend devem ser derivadas do token validado.
- `client_secret` nunca deve ser armazenado em configuração do Gateway,
  logs ou stage variables expostas.

## Autorização por escopo

O Gateway pode aplicar uma autorização preliminar por rota:

```text
visitor:read
visitor:write
visitor:validate
package:read
package:write
tenants.read
tenants.create
```

Essa verificação é complementar. O backend deve repetir a autorização e
validar o isolamento por tenant.

## Limites e proteção

- Throttling por aplicação e origem.
- Rate limit específico para `/v1/auth/token`.
- Limite de payload para JSON.
- Upload de imagem preferencialmente por URL assinada, não pelo Gateway.
- Timeout menor que o timeout do cliente.
- Circuit breaker ou resposta controlada quando o backend estiver indisponível.
- WAF e proteção contra abuso em endpoints públicos.

## CORS

Somente origens conhecidas devem ser liberadas por ambiente. Não utilizar `*`
em produção quando houver credenciais ou bearer tokens. O ambiente dev publicado
usa `https://d3um5ox5d9vgy1.cloudfront.net`.

Headers permitidos:

```text
Authorization
Content-Type
Accept
correlationId
flowId
channelId
tenantId
```

## Respostas

O Gateway deve preservar o status HTTP e o envelope do backend:

```json
{
  "success": false,
  "error": {
    "code": "TENANT_ACCESS_DENIED",
    "message": "Acesso negado.",
    "correlationId": "uuid"
  }
}
```

Quando o Gateway gerar uma resposta, deve usar códigos próprios e não mascarar
o `correlationId`:

| HTTP | Código |
|---:|---|
| `400` | `GATEWAY_INVALID_REQUEST` |
| `401` | `GATEWAY_AUTHENTICATION_REQUIRED` |
| `403` | `GATEWAY_SCOPE_DENIED` |
| `413` | `GATEWAY_PAYLOAD_TOO_LARGE` |
| `429` | `GATEWAY_RATE_LIMITED` |
| `502` | `BACKEND_UNAVAILABLE` |
| `504` | `BACKEND_TIMEOUT` |

## Observabilidade

Registrar sem dados sensíveis:

- `correlationId`;
- `flowId`;
- `channelId`;
- método e rota;
- status HTTP;
- latência;
- `clientId`, quando disponível;
- resultado do throttling.

Nunca registrar `client_secret`, senha, access token, refresh token, imagem ou
payload completo com dados pessoais.

## Contrato de integração

O Gateway deve encaminhar para o backend:

```text
method
path
query parameters
sanitized headers
body
correlationId
```

O adapter de entrada do backend deve continuar sendo o responsável por
converter o request externo em command de domínio. Nenhum detalhe do API
Gateway deve entrar nos models ou use cases.
