# Modelo de escopo por account

## Objetivo

Consolidar `accounts` como raiz de negócio, mantendo `tenants` como vínculo
técnico 1:1. Pessoas pertencem a um tenant; usuários referenciam somente uma
pessoa; tabelas funcionais usam `tenant_id`.

## Regras

- `accounts.status` é o estado do condomínio.
- `persons.tenant_id` é obrigatório e referencia `tenants`.
- `users.person_id` é obrigatório e único; `users` não duplica o escopo.
- `residents`, `packages`, `visitor_invitations` e `visitor_visits` usam
  `tenant_id` como escopo principal.
- `person_id` aparece apenas em relações de ownership (`users`,
  `visitor_invitations` e pessoa que atendeu uma visita).
- `tenants.account_id` é obrigatório e único; tenant não participa da
  autorização.

## Migração

A migration deve copiar os vínculos existentes antes de remover as colunas
legadas de `account_id`. Registros órfãos, nulos ou ambíguos devem interromper
o Flyway com erro explícito; nenhum dado pode ser escolhido ou apagado
silenciosamente.

## Autenticação

O contrato final dos claims e da autorização JWT está definido em
[`../005-account-scope-auth/spec.md`](../005-account-scope-auth/spec.md):
tokens operacionais usam `scope`, `personId`, `tenantId` e `accountId`, todos
derivados pela cadeia persistida.

## Critérios de aceite

- [ ] A migration cria `persons`, preserva usuários e preenche `person_id`.
- [ ] Todas as tabelas funcionais têm `tenant_id NOT NULL` e FK para
  `tenants`.
- [ ] Relações de morador, convite, visita e ownership têm FKs coerentes.
- [ ] As entidades, models e repositories persistem e consultam por account.
- [ ] O build Gradle e os testes focados passam.
