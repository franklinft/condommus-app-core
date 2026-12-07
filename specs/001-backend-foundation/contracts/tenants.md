# Contrato: tenants

## Criar tenant

`POST /v1/tenants`

Request:

```json
{
  "name": "Residencial Milano 1",
  "cnpj": "12345678000190",
  "host": "milano1.condommus.com.br"
}
```

Response `201 Created`:

```json
{
  "id": "uuid",
  "name": "Residencial Milano 1",
  "cnpj": "12345678000190",
  "host": "milano1.condommus.com.br",
  "status": "ACTIVE"
}
```

A rota exige autenticação de um administrador global com a permissão `ALL`.
A criação não fica limitada a um tenant associado ao token.

Erros de validação do CNPJ ou host retornam `400 Bad Request`; colisões de CNPJ
ou host retornam `409 Conflict`; e usuários sem a permissão global retornam
`403 Forbidden`. O endpoint de erro da aplicação deve preservar esses status,
sem convertê-los em `403` durante o despacho interno de erro.

## Listar tenants

`GET /v1/tenants`

Header:

```http
Authorization: Bearer <accessToken>
```

A consulta exige autenticação de um administrador global com a permissão `ALL`
e retorna todos os tenants disponíveis no catálogo, com o status da account
associada.

Response:

```json
[
  {
    "id": "uuid",
    "name": "Residencial Milano 1",
    "cnpj": "12345678000190",
    "host": "milano1.condommus.com.br",
    "status": "ACTIVE"
  }
]
```

`cnpj` é obrigatório, deve ser normalizado para somente dígitos e único. O
`host` é obrigatório, completo, válido e único. Colisões devem retornar erro
explícito de conflito; o frontend não deve deduzir essa regra a partir de
status HTTP genérico.

## Atualizar status

`PUT /v1/tenants/status`

Header obrigatório:

```text
tenantId: tenant-1
```

Request:

```json
{
  "status": "INACTIVE"
}
```

A operação altera `accounts.status`, exige permissão global `ALL` e retorna o
tenant atualizado. Tenant inexistente retorna `404`; usuários sem permissão
global retornam `403`.
