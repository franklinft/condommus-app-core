# Modelo de dados usado pela autenticação

```text
accounts(id, status)
tenants(id, account_id -> accounts.id)
persons(id, tenant_id -> tenants.id)
users(id, person_id -> persons.id, email, role, active)
```

O contexto operacional é resolvido por
`users.person_id -> persons.tenant_id -> tenants.account_id`. `accountId` é
derivado apenas para o token e para o perfil; não existe como escopo
persistido em `users`.
