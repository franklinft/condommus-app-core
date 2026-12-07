# Modelo de dados

## Account

| Campo | Tipo | Regra |
|---|---|---|
| `id` | bigint | Identificador da raiz de negócio |
| `name` | varchar | Obrigatório |
| `status` | enum | Única situação de negócio: `ACTIVE`, `INACTIVE`, `SUSPENDED`, `CANCELLED` |

## Tenant

| Campo | Tipo | Regra |
|---|---|---|
| `id` | UUID | Identificador |
| `name` | varchar | Obrigatório |
| `cnpj` | varchar(14) | Obrigatório em novos tenants, normalizado e único |
| `host` | varchar(253) | Obrigatório em novos tenants, válido e único |
| `accountId` | bigint | Obrigatório, único e FK para `accounts(id)` |
| `createdAt` | timestamp | Gerado pelo servidor |

Registros legados podem permanecer nulos durante a migração cadastral; o
backend não permite criar novos registros sem CNPJ e host.

`tenant` é somente contexto técnico. Cada tenant possui exatamente uma
account, e `tenant.status`/`tenant.active` não existem. A migration
`V8__make_account_business_root.sql` associa registros legados por
`accounts.tenant_id`, falhando explicitamente quando a associação é ausente,
órfã ou ambígua, e então remove a coluna legada.

## Person / User

| Campo | Tipo | Regra |
|---|---|---|
| `Person.id` | UUID | `personId` |
| `Person.tenantId` | UUID | Obrigatório; FK para `tenants(id)` |
| `Person.name` | varchar | Obrigatório |
| `User.id` | UUID | Identificador da credencial |
| `email` | varchar | Único |
| `passwordHash` | varchar | Nunca exposto |
| `User.personId` | UUID | Obrigatório; único e FK para `persons(id)` |
| `role` | varchar | Papel operacional |
| `active` | boolean | Credencial habilitada |

`users` contém somente `person_id` como vínculo de domínio. `tenant_id`,
`account_id`, `name` e `account_status` não são persistidos em `users`; o
contexto operacional é derivado pela cadeia `users.person_id ->
persons.tenant_id -> tenants.account_id -> accounts.status`. A tabela `users`
não representa administradores globais e sua constraint
`ck_users_not_global_admin` rejeita o papel reservado `ADMIN`.

## GlobalAdmin

| Campo | Tipo | Regra |
|---|---|---|
| `id` | varchar | Identificador |
| `name` | varchar(150) | Obrigatório |
| `email` | varchar(255) | Obrigatório e único |
| `passwordHash` | varchar(255) | Nunca exposto |
| `active` | boolean | Default `true` |
| `createdAt` | timestamp | Gerado pelo servidor |

`global_admins` é a única tabela para identidades sem tenant. O campo
`scope` deve ser `ADMIN`; a autenticação e o bootstrap usam essa identidade
sem criar registros em `users`.

## Resident

`id`, `tenantId`, `name`, `apartment`, `address` e `block`.

## VisitorInvitation

`id`, `tenantId`, `personId`, `residentId`, `name`, `visitorType`,
`authorizationMode`, `apartment`, `block`, `createdAt`, `expiresAt`,
`status`, `qrCodeTokenHash`, `publicUrl` e timestamps de autorização/validação.

Estados:

```text
PENDING
AWAITING_CONFIRMATION
VALIDATED
DENIED
REVOKED
EXPIRED
```

## VisitorVisit

`id`, `tenantId`, `invitationId`, `validationId`, `visitorName`,
`visitorType`, `authorizationMode`, `apartment`, `block`, `arrivedAt`,
`invitationStatus`, `status`, `attendedAt` e `attendedByPersonId`.

`validationId` é único para impedir o registro duplicado de uma mesma leitura.
O status da visita começa em `WAITING` e passa para `ATTENDED` somente após a
ação manual da portaria. A visita mantém um snapshot dos dados exibidos no
painel, enquanto o status atual do convite é consultado para refletir a
autorização posterior do morador.

## Package

`id`, `tenantId`, `residentId`, `recipientName`, `apartment`, `address`,
`carrier`, `trackingCode`, `status`, `receivedAt` e `photoUrl`.

## Integridade

- Todas as entidades funcionais devem possuir `tenantId` e FK para `tenants`.
- `global_admins` é a exceção: representa somente identidades de plataforma e
  não possui `tenant_id`.
- `users.person_id` não pode ser nulo e referencia `persons(id)`.
- `tenants.account_id` não pode ser nulo, é único e referencia `accounts(id)`.
- `accounts.status` é a única fonte de status de negócio do condomínio.
- O JWT autoriza `global_admins` por `scope=ADMIN`, sem contexto, e usuários
  operacionais por `scope`, `personId`, `tenantId` e `accountId`. Os três
  últimos claims operacionais são derivados da cadeia persistida; nenhum é
  aceito como contexto fornecido pelo cliente.
- `accounts` é uma tabela compartilhada. Quando houver associação técnica,
  ela é resolvida por `tenants.account_id`; `accounts` não possui `tenant_id`.
- `residentId` deve pertencer ao mesmo tenant do registro.
- Convite e encomenda não podem apontar para pessoa ou morador de outro tenant.
- Tokens de convite não devem ser persistidos em texto puro.

## Associação vigente

A cadeia final é `accounts -> tenants -> persons -> users`; consulte o diagrama
ER em [`006-tenant-user-association/data-model.md`](../006-tenant-user-association/data-model.md).
