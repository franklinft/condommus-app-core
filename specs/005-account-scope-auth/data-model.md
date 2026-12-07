# Dados usados na autenticação

```text
accounts(id, status)
tenants(id, account_id)
persons(id, tenant_id)
users(person_id, email, role, active)
global_admins(id, email, scope, active)
```

O token operacional referencia `users.person_id` como identidade e contém
`personId`, `tenantId` e `accountId` derivados pela cadeia
`users.person_id -> persons.tenant_id -> tenants.account_id`. A autorização
valida `accounts.status` no momento da requisição.
