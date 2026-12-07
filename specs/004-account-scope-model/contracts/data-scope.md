# Contrato de persistência por tenant

O contexto funcional recebido pelos casos de uso é o `tenantId` derivado do
usuário autenticado. As consultas de moradores, encomendas, convites e portaria
devem filtrar por esse valor. `accountId` é derivado para autorização e não é
uma coluna das tabelas funcionais.

A autenticação/JWT é definida no contrato
[`../005-account-scope-auth/contracts/auth.md`](../../005-account-scope-auth/contracts/auth.md).
Tokens operacionais usam `accountId`, `personId` e `tenantId`, derivados pela
cadeia `users.person_id -> persons.tenant_id -> tenants.account_id`.
