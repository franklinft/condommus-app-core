# Contrato HTTP de autenticação tenant-user

## Access token operacional

```json
{
  "sub": "usuario@exemplo.com",
  "identityType": "TENANT_USER",
  "scope": "RESIDENT",
  "personId": "person-uuid",
  "tenantId": "tenant-uuid",
  "accountId": 1
}
```

`accountId` é derivado de `tenants.account_id`; não é persistido em `users`.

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
e-mail, nome, permissões, `accountStatus` e `active`.
