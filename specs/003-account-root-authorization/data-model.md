# Modelo de dados

## Relação de autorização

```text
tenants(id, account_id NOT NULL UNIQUE FK accounts.id)
accounts(id, status)
persons(id, tenant_id NOT NULL FK tenants.id)
users(person_id NOT NULL UNIQUE FK persons.id)
functional tables(..., tenant_id NOT NULL FK tenants.id)
```

`accounts.status` é a única situação de negócio usada para autorizar
operações. `tenants` não possui `status` nem `active`.

Administradores globais ficam em `global_admins` e não possuem `tenant_id` ou
`account_id`.

O contexto de um usuário operacional é derivado por
`users.person_id -> persons.tenant_id -> tenants.account_id`; `users` não
duplica `tenant_id` ou `account_id`.
