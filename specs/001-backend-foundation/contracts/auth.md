# Contrato: autenticação

## Gerar token

`POST /v1/auth/token`

```json
{
  "email": "usuario@exemplo.com",
  "password": "senha"
}
```

Response esperada:

```json
{
  "accessToken": "jwt",
  "expiresIn": 120,
  "refreshToken": "jwt"
}
```

Para usuários operacionais, o JWT contém os claims de contexto autorizado:

```json
{
  "sub": "usuario@exemplo.com",
  "scope": "CONCIERGE",
  "accountId": 1,
  "personId": "person-uuid",
  "iat": 1796349618,
  "exp": 1796349738
}
```

O estado da account é consultado em `accounts.status`; `tenantId` e
`tenantActive` não são emitidos. Accounts diferentes de `ACTIVE` não autorizam
recursos protegidos.

O perfil autenticado está disponível em:

`GET /v1/auth/profile`

O endpoint exige:

```http
Authorization: Bearer <accessToken>
```

O backend deve extrair os claims do token validado e não aceitar
`accountId` ou `tenantId` informados pelo cliente. A resposta é:

Além dos campos de identidade e status existentes, a resposta inclui o papel
efetivo e as permissões derivadas pelo backend:

```json
{
  "scope": "ADMIN",
  "email": "admin@exemplo.com",
  "name": "Administrador",
  "role": "ADMIN",
  "permissions": ["ALL"],
  "accountStatus": "ACTIVE",
  "active": true,
  "accountId": null,
  "personId": null
}
```

O endpoint mantém a consulta do próprio perfil para qualquer usuário
autenticado com token válido. No JWT e no perfil do administrador global,
persistido em `global_admins`, não existem `tenantId`, `accountId` ou
`personId`.
O administrador global recebe a permissão global `ALL`; os demais papéis
recebem somente permissões granulares e permanecem limitados ao próprio tenant.
O filtro rejeita usuários operacionais quando o par `accountId + personId` não
corresponde ao usuário persistido, quando o `scope` do token não corresponde ao
papel persistido ou quando `accounts.status` é diferente de `ACTIVE`. Não há
validação de `tenant.status` ou `tenant.active`.
As permissões não são aceitas do cliente nem armazenadas como segredo; são
derivadas do papel persistido no backend.

## Renovar token

`POST /v1/auth/refresh`

```json
{
  "refreshToken": "jwt"
}
```

Credenciais inválidas, token inválido e conta inativa devem retornar erro
sem revelar qual informação falhou.
