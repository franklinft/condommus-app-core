# Autenticação operacional por tenant

## Objetivo

Emitir e validar o contexto operacional pela associação efetiva
`user -> person -> tenant -> account`, sem persistir `tenant_id` ou
`account_id` em `users`.

## Regras

1. O access token de usuário operacional contém `scope`, `personId` e
   `tenantId`. Pode conter `accountId` como claim derivada, mas esse valor
   nunca é lido de uma coluna de `users`.
2. O filtro JWT localiza o usuário pelo par `tenantId + personId`, resolve a
   account pelo `tenant.account_id` e valida `accounts.status = ACTIVE`.
3. E-mail, papel, pessoa, tenant e estado do usuário devem continuar coerentes
   com os claims; qualquer divergência retorna `401 Unauthorized`.
4. Login e refresh só emitem tokens para usuários ativos com pessoa, tenant e
   account existentes e account ativa.
5. O perfil expõe `tenantId`, `personId`, `accountId` derivado, escopo e o
   status atual da account.
6. Administradores globais permanecem com `scope=ADMIN`, sem `tenantId`,
   `accountId` ou `personId`.

## Critérios de aceite

- Tokens operacionais contêm `tenantId` e `personId`, e o `accountId`, quando
  presente, corresponde ao `tenant.account_id`.
- Tokens globais não contêm contexto operacional.
- Usuário, pessoa, tenant, account ou status inválidos não autenticam.
- Login, refresh, filtro e perfil usam a cadeia efetiva de associação.
- Testes e build Gradle passam.

## Erros

- JWT inválido, claims ausentes ou contexto incoerente: `401 Unauthorized`.
- Account inativa: `401 Unauthorized` em login, refresh e recursos protegidos.
