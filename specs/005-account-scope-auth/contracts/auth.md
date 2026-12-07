# Contrato HTTP de autenticação por account

## Access token operacional

Claims de contexto:

```json
{
  "sub": "usuario@exemplo.com",
  "identityType": "TENANT_USER",
  "scope": "RESIDENT",
  "accountId": 1,
  "personId": "person-uuid",
  "tenantId": "tenant-uuid",
  "iat": 1796349618,
  "exp": 1796349738
}
```

`tenantId` é derivado de `users.person_id -> persons.tenant_id`; `accountId`
é derivado de `tenants.account_id`. `tenantActive` não é emitido.

## Access token global

```json
{
  "sub": "admin@exemplo.com",
  "identityType": "GLOBAL_ADMIN",
  "globalAdminId": "admin-uuid",
  "scope": "ADMIN"
}
```

O token global não contém `accountId`, `personId` ou `tenantId`.

## Perfil

`GET /v1/auth/profile` retorna `scope`, `accountId`, `tenantId`, `personId`,
e-mail, nome, permissões, `accountStatus` e `active`. Campos de
account/person/tenant são nulos para administrador global.

## Associação vigente

`tenantId` e `accountId` do contexto JWT são derivados de
`users.person_id -> persons.tenant_id -> tenants.account_id`; `users` não possui
colunas `tenant_id` ou `account_id`.
