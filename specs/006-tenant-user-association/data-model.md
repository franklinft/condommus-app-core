# Modelo de dados

A cadeia efetiva de autorização é `users.person_id -> persons.tenant_id ->
tenants.account_id -> accounts.status`. O login não replica os identificadores
de tenant ou account.

```mermaid
erDiagram
    ACCOUNTS ||--|| TENANTS : "account_id"
    TENANTS ||--o{ PERSONS : "tenant_id"
    PERSONS ||--o{ USERS : "person_id"
    TENANTS ||--o{ RESIDENTS : "tenant_id"
    TENANTS ||--o{ PACKAGES : "tenant_id"
    TENANTS ||--o{ VISITOR_INVITATIONS : "tenant_id"
    TENANTS ||--o{ VISITOR_VISITS : "tenant_id"
    PERSONS ||--o{ VISITOR_INVITATIONS : "person_id"
    PERSONS ||--o{ VISITOR_VISITS : "attended_by_person_id"
    RESIDENTS ||--o{ PACKAGES : "resident_id"
    RESIDENTS ||--o{ VISITOR_INVITATIONS : "resident_id"
    VISITOR_INVITATIONS ||--o{ VISITOR_VISITS : "invitation_id"

    ACCOUNTS {
        bigint id PK
        varchar name
        varchar status
    }
    TENANTS {
        varchar id PK
        bigint account_id FK UK
        varchar name
        varchar cnpj
        varchar host
    }
    PERSONS {
        varchar id PK
        varchar tenant_id FK
        varchar name
    }
    USERS {
        varchar id PK
        varchar person_id FK UK
        varchar email UK
        varchar password_hash
        varchar role
        boolean active
    }
    RESIDENTS {
        varchar id PK
        varchar tenant_id FK
    }
    PACKAGES {
        varchar id PK
        varchar tenant_id FK
        varchar resident_id FK
    }
    VISITOR_INVITATIONS {
        varchar id PK
        varchar tenant_id FK
        varchar person_id FK
        varchar resident_id FK
    }
    VISITOR_VISITS {
        varchar id PK
        varchar tenant_id FK
        varchar invitation_id FK
        varchar attended_by_person_id FK
    }
    GLOBAL_ADMINS {
        varchar id PK
        varchar email UK
        varchar scope
        boolean active
    }
    REFRESH_TOKENS {
        varchar id PK
        varchar token_hash UK
        varchar email
        varchar identity_type
        timestamp expires_at
        timestamp revoked_at
    }
```

`global_admins` e `refresh_tokens` são identidades e credenciais transversais;
não pertencem a um tenant.
