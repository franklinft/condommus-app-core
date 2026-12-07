# Modelo de dados

```text
accounts(id, name, status)
tenants(id, account_id UNIQUE NOT NULL -> accounts.id)
persons(id, tenant_id NOT NULL -> tenants.id, name)
users(id, person_id NOT NULL UNIQUE -> persons.id)
residents(id, tenant_id NOT NULL -> tenants.id)
packages(id, tenant_id NOT NULL -> tenants.id, resident_id -> residents)
visitor_invitations(id, tenant_id NOT NULL -> tenants.id,
                    person_id -> persons, resident_id -> residents)
visitor_visits(id, tenant_id NOT NULL -> tenants.id,
               invitation_id -> visitor_invitations,
               attended_by_person_id -> persons)
```

As FKs para `tenants` e as FKs de ownership impedem referências cruzadas entre
condomínios. `users` contém somente `person_id`; o escopo é derivado pela
cadeia `users -> persons -> tenants -> accounts`.
